# from datetime import datetime

# import pika
# import json

# import requests

# RABBITMQ_HOST = "localhost"
# EXCHANGE_NAME = "ai.verification.exchange"
# QUEUE_NAME = "ai.verification.queue"
# FASTAPI_VERIFICATION_URL = "http://localhost:3737/analyze-issue"
# FASTAPI_COMPLETION_URL = "http://localhost:3737/verify-completion"

# def handle_issue_verification(body,properties):
#     data = json.loads(body)

#     print("Received:", data)

#     issue_id = data["issueId"]
#     image_url = data["imageUrl"]

#     print("Received at:", datetime.now(), data)

#     img_bytes = requests.get(image_url).content

#     files = {
#         "image_file": ("image.jpg", img_bytes, "image/jpeg")
#     }

#     response = requests.post(
#         FASTAPI_COMPLETION_URL,
#         files=files
#     )

#     ai_result = response.json()
#     correlation_id = properties.correlation_id
    
#     print("AI Response:", ai_result)
#     send_response(correlation_id, issue_id, ai_result)


# def callback(ch, method, properties, body):
#     try:
#         process_message(body, properties)
#         ch.basic_ack(delivery_tag=method.delivery_tag)
#     except Exception as e:
#         print("Error:", e)
#         ch.basic_nack(delivery_tag=method.delivery_tag)


# def start_consumer():
#     connection = pika.BlockingConnection(
#         pika.ConnectionParameters(host=RABBITMQ_HOST)
#     )
#     channel = connection.channel()

#     # Declare queue
#     channel.queue_declare(queue=QUEUE_NAME, durable=True)
    
#     # Declare exchange
#     channel.exchange_declare(
#         exchange=EXCHANGE_NAME, 
#         exchange_type="topic",
#         durable=True
#     )
    
#     # Bind queue to exchange
#     channel.queue_bind(
#         exchange=EXCHANGE_NAME,
#         queue=QUEUE_NAME,
#         routing_key=ROUTING_KEY
#     )

#     # Start consuming
#     channel.basic_consume(
#         queue=QUEUE_NAME,
#         on_message_callback=callback
#     )

#     print("🚀 Waiting for messages...")
#     channel.start_consuming()
   
# def send_response(issue_id, result):
#     connection = pika.BlockingConnection(
#         pika.ConnectionParameters(host="localhost")
#     )
#     channel = connection.channel()

#     # Declare exchange
#     channel.exchange_declare(
#         exchange="ai.response.exchange",
#         exchange_type="direct",
#         durable=True
#     )

#     # ✅ ADD THIS
#     channel.queue_declare(queue="ai.response.queue", durable=True)

#     channel.queue_bind(
#         exchange="ai.response.exchange",
#         queue="ai.response.queue",
#         routing_key="ai.response.key"
#     )

#     message = {
#         "issueId": issue_id,
#         "result": result
#     }

#     channel.basic_publish(
#         exchange="ai.response.exchange",
#         routing_key="ai.response.key",
#         body=json.dumps(message)
#     )

#     print("✅ Sent response to RabbitMQ")

#     connection.close()

# if __name__ == "__main__":
#     start_consumer()
# from datetime import datetime

# import pika
# import json

# import requests

# RABBITMQ_HOST = "localhost"
# EXCHANGE_NAME = "ai.verification.exchange"
# QUEUE_NAME = "ai.verification.queue"
# FASTAPI_VERIFICATION_URL = "http://localhost:3737/analyze-issue"
# FASTAPI_COMPLETION_URL = "http://localhost:3737/verify-completion"

# def handle_issue_verification(body):
#     data = json.loads(body)

#     print("Received:", data)

#     issue_id = data["issueId"]
#     image_url = data["imageUrl"]

#     print("Received at:", datetime.now(), data)

#     img_bytes = requests.get(image_url).content

#     files = {
#         "image_file": ("image.jpg", img_bytes, "image/jpeg")
#     }

#     response = requests.post(
#         FASTAPI_VERIFICATION_URL,
#         files=files
#     )

#     ai_result = response.json()
    
#     print("AI Response:", ai_result)
#     send_response( issue_id, ai_result,"verification")


# def handle_completion_verification(body):
#     data = json.loads(body)

#     print("Received:", data)

#     issue_id = data["issueId"]
#     before_image_url = data["before"]
#     after_image_url = data["after"]

#     print("Received at:", datetime.now(), data)

#     before_img_bytes = requests.get(before_image_url).content
#     after_img_bytes = requests.get(after_image_url).content

#     files = {
#         "before": ("image.jpg", before_img_bytes, "image/jpeg"),
#         "after": ("image.jpg", after_img_bytes, "image/jpeg")
#     }

#     response = requests.post(
#         FASTAPI_COMPLETION_URL,
#         files=files
#     )

#     ai_result = response.json()
    
#     print("AI Response:", ai_result)
#     send_response( issue_id, ai_result,"completion")


# def callback(ch, method, properties, body):
#     try:
#         if method.routing_key == "issue.verification.key":
#             handle_issue_verification(body)
#         elif method.routing_key == "completion.verification.key":
#             handle_completion_verification(body)
            
#         ch.basic_ack(delivery_tag=method.delivery_tag)
#     except Exception as e:
#         print("Error:", e)
#         ch.basic_nack(delivery_tag=method.delivery_tag)


# def start_consumer():
#     connection = pika.BlockingConnection(
#         pika.ConnectionParameters(host=RABBITMQ_HOST)
#     )
#     channel = connection.channel()

#     # Declare queue
#     channel.queue_declare(queue=QUEUE_NAME, durable=True)
    
#     # Declare exchange
#     channel.exchange_declare(
#         exchange=EXCHANGE_NAME, 
#         exchange_type="topic",
#         durable=True
#     )
    
#     # Bind queue to exchange
#     channel.queue_bind(
#         exchange=EXCHANGE_NAME,
#         queue=QUEUE_NAME,
#         routing_key=ROUTING_KEY
#     )

#     # Start consuming
#     channel.basic_consume(
#         queue=QUEUE_NAME,
#         on_message_callback=callback
#     )

#     print("🚀 Waiting for messages...")
#     channel.start_consuming()
   
# def send_response(issue_id, result,response_type):
#     connection = pika.BlockingConnection(
#         pika.ConnectionParameters(host="localhost")
#     )
#     channel = connection.channel()

#     # Declare exchange
#     channel.exchange_declare(
#         exchange="ai.response.exchange",
#         exchange_type="direct",
#         durable=True
#     )

#     # ✅ ADD THIS
#     channel.queue_declare(queue="ai.response.queue", durable=True)

#     routing_key = "ai.response.issue" if response_type == "verification" else "ai.response.completion"
    
#     channel.queue_bind(
#         exchange="ai.response.exchange",
#         queue="ai.response.queue",
#         routing_key=routing_key
#     )

#     message = {
#         "issueId": issue_id,
#         "result": result
#     }

#     channel.basic_publish(
#         exchange="ai.response.exchange",
#         routing_key=routing_key,
#         body=json.dumps(message)
#     )

#     print("✅ Sent response to RabbitMQ")

#     connection.close()

# if __name__ == "__main__":
#     start_consumer()

import pika
import json
import requests
from datetime import datetime

RABBITMQ_HOST = "localhost"
EXCHANGE_NAME = "ai.verification.exchange"

ISSUE_QUEUE = "ai.issue.queue"
COMPLETION_QUEUE = "ai.completion.queue"

FASTAPI_VERIFICATION_URL = "http://localhost:3737/analyze-issue"
FASTAPI_COMPLETION_URL = "http://localhost:3737/verify-completion"


# 🔥 ISSUE VERIFICATION
def handle_issue_verification(body):
    data = json.loads(body)

    issue_id = data["issueId"]
    image_url = data["imageUrl"]

    print("📩 Issue Verification:", issue_id)

    img_bytes = requests.get(image_url).content

    files = {
        "image_file": ("image.jpg", img_bytes, "image/jpeg")
    }

    response = requests.post(FASTAPI_VERIFICATION_URL, files=files)

    ai_result = response.json()

    send_response(issue_id, ai_result, "issue")


# 🔥 COMPLETION VERIFICATION
def handle_completion_verification(body):
    data = json.loads(body)

    issue_id = data["issueId"]
    before_url = data["beforeImage"]
    after_url = data["afterImage"]

    print("📩 Completion Verification:", issue_id)

    files = {
        "before": ("before.jpg", requests.get(before_url).content, "image/jpeg"),
        "after": ("after.jpg", requests.get(after_url).content, "image/jpeg"),
    }

    response = requests.post(FASTAPI_COMPLETION_URL, files=files)

    ai_result = response.json()

    send_response(issue_id, ai_result, "completion")


# 🔥 RESPONSE SENDER
def send_response(issue_id, result, response_type):
    connection = pika.BlockingConnection(
        pika.ConnectionParameters(host=RABBITMQ_HOST)
    )
    channel = connection.channel()

    channel.exchange_declare(
        exchange="ai.response.exchange",
        exchange_type="topic",
        durable=True
    )

    routing_key = (
        "ai.response.issue"
        if response_type == "issue"
        else "ai.response.completion"
    )

    message = {
        "issueId": issue_id,
        "result": result
    }

    channel.basic_publish(
        exchange="ai.response.exchange",
        routing_key=routing_key,  # ✅ FIXED
        body=json.dumps(message)
    )

    print(f"✅ Sent {response_type} response")

    connection.close()


# 🔥 CALLBACKS
def issue_callback(ch, method, properties, body):
    try:
        handle_issue_verification(body)
        ch.basic_ack(delivery_tag=method.delivery_tag)
    except Exception as e:
        print("❌ Error:", e)
        ch.basic_nack(delivery_tag=method.delivery_tag)


def completion_callback(ch, method, properties, body):
    try:
        handle_completion_verification(body)
        ch.basic_ack(delivery_tag=method.delivery_tag)
    except Exception as e:
        print("❌ Error:", e)
        ch.basic_nack(delivery_tag=method.delivery_tag)


# 🚀 START CONSUMER
def start_consumer():
    connection = pika.BlockingConnection(
        pika.ConnectionParameters(host=RABBITMQ_HOST)
    )
    channel = connection.channel()

    channel.exchange_declare(
        exchange=EXCHANGE_NAME,
        exchange_type="topic",
        durable=True
    )

    # ✅ ISSUE QUEUE
    channel.queue_declare(queue=ISSUE_QUEUE, durable=True)
    channel.queue_bind(
        exchange=EXCHANGE_NAME,
        queue=ISSUE_QUEUE,
        routing_key="ai.verify.issue"
    )

    # ✅ COMPLETION QUEUE
    channel.queue_declare(queue=COMPLETION_QUEUE, durable=True)
    channel.queue_bind(
        exchange=EXCHANGE_NAME,
        queue=COMPLETION_QUEUE,
        routing_key="ai.verify.completion"
    )

    channel.basic_consume(
        queue=ISSUE_QUEUE,
        on_message_callback=issue_callback
    )

    channel.basic_consume(
        queue=COMPLETION_QUEUE,
        on_message_callback=completion_callback
    )

    print("🚀 AI Consumer Running...")

    channel.start_consuming()


if __name__ == "__main__":
    start_consumer()