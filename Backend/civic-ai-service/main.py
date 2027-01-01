import os
import io
import json
from typing import Optional
from fastapi import FastAPI, UploadFile, File, HTTPException
from pydantic import BaseModel
from dotenv import load_dotenv
import google.generativeai as genai
from PIL import Image

# 1. Load configuration
load_dotenv()
api_key = os.getenv("GEMINI_API_KEY")

if not api_key:
    raise ValueError("GEMINI_API_KEY not found. Please add it to your .env file.")

genai.configure(api_key=api_key)
model = genai.GenerativeModel('gemini-2.5-flash')

app = FastAPI(title="Civic Issue AI Agent Service")


# --- Logic Flow Diagram ---
# 

@app.post("/analyze-issue")
async def analyze_civic_issue(image_file: UploadFile = File(...)):
    """
    The main pipeline that chains the Verifier Agent and the Severity Agent.
    """
    # 2. Process the uploaded image
    try:
        content = await image_file.read()
        img = Image.open(io.BytesIO(content))
    except Exception:
        raise HTTPException(status_code=400, detail="Invalid image file.")
    

    # --- AGENT 1: THE VERIFIER ---
    # Goal: Filter out non-civic issues (selfies, food, random objects)
    verifier_prompt = """
    Identify if this image contains a valid urban civic issue (e.g., potholes, 
    garbage, broken lights, water leaks). 
    Return JSON: {"is_valid": bool, "issue_type": string or null}
    """
    
    verifier_response = model.generate_content(
        [verifier_prompt, img],
        generation_config={"response_mime_type": "application/json"}
    )
    
    verifier_data = json.loads(verifier_response.text)

    # 3. Decision Logic: Should we continue?
    if not verifier_data.get("is_valid"):
        return {
            "status": "rejected",
            "message": "No valid civic issue detected in the image.",
            "data": verifier_data
        }

    # --- AGENT 2: THE SEVERITY ANALYZER ---
    issue_type = verifier_data.get("issue_type")
    
    # We double the curly braces {{ }} so they are sent as literal text to the AI
    severity_prompt = (
        f"This image shows a confirmed civic issue: {issue_type}. "
        "Analyze the severity on a scale of 1 (Low) to 3 (High/Danger). "
        "Consider public safety and urgency. "
        "Return ONLY a JSON object: {{'severity_score': int, 'reasoning': 'string'}}"
    )

    severity_response = model.generate_content(
        [severity_prompt, img],
        generation_config={"response_mime_type": "application/json"}
    )
    
    severity_data = json.loads(severity_response.text)

    # 4. Final Aggregated Response
    return {
        "status": "success",
        "verification": verifier_data,
        "analysis": severity_data,
        "final_verdict": {
            "type": issue_type,
            "priority": severity_data.get("severity_score")
        }
    }
    
@app.post("/verify-completion")
async def verify_completion(
    before: UploadFile = File(...),
    after: UploadFile = File(...)
):
    before_img = Image.open(io.BytesIO(await before.read()))
    after_img = Image.open(io.BytesIO(await after.read()))

    prompt = """
    Compare these two images:
    - First image: original civic issue
    - Second image: worker completion proof

    Determine if issue is resolved.

    Return JSON:
    {
        "is_resolved": true/false,
        "confidence": float,
        "reason": "string"
    }
    """

    response = model.generate_content(
        [prompt, before_img, after_img],
        generation_config={"response_mime_type": "application/json"}
    )

    return json.loads(response.text)

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=3737)