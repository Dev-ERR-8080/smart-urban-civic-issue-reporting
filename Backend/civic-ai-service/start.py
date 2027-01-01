import uvicorn
import os

port = int(os.getenv("PORT", 3737))

if __name__ == "__main__":
    uvicorn.run(
        "main:app",
        host="0.0.0.0",
        port=port,
        reload=True
    )