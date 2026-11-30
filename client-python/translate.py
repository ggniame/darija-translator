import getpass

import requests

URL = "http://localhost:8080/server-1.0-SNAPSHOT/restapi/translator/translate"
USERNAME = "translator"


def translate(text, password):
    response = requests.post(
        URL,
        json={"text": text},
        auth=(USERNAME, password),
        timeout=60,
    )
    response.raise_for_status()
    return response.json()["translation"]


if __name__ == "__main__":
    password = getpass.getpass("Password: ")
    text = input("Text to translate: ")
    print(translate(text, password))