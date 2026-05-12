from openai import OpenAI
import os
key = os.getenv("DEEPSEEK_API_KEY")
client = OpenAI(
    api_key=key,
    base_url="https://api.deepseek.com",
)
response = client.chat.completions.create(
    model="deepseek-v4-flash",
    messages=[
        {"role": "user", "content": "who are you?"}
    ]
)
print(response.choices[0].message.content)