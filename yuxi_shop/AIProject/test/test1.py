import requests
response = requests.post("http://localhost:1111/ai/getAllShops")
print(response.text)