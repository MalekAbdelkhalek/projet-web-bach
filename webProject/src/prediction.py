from flask import Flask, request, jsonify
import pandas as pd
import requests

app = Flask(__name__)

@app.route('/fetch_expenses', methods=['GET'])
def fetch_expenses():
    # Get the token from the request headers
    token = request.headers.get('Authorization')

    if token:
        # Define the API endpoint
        url = 'http://localhost:8080/api/get/allExpenses'

        # Define the headers with the token
        headers = {
            'Authorization': token
        }

        # Make a GET request to fetch the data with headers
        response = requests.get(url, headers=headers)

        if response.status_code == 200:
            # Parse the JSON response
            data = response.json()

            # Convert the data into a pandas DataFrame
            df = pd.DataFrame(data)

            # Convert the DataFrame to JSON and return it
            return df.to_json(orient='records'), 200
        else:
            return jsonify({'error': f'Failed to fetch data. Status code: {response.status_code}'}), response.status_code
    else:
        return jsonify({'error': 'Authorization token is missing'}), 400

if __name__ == '__main__':
    app.run(debug=True)

#http://localhost:8080/api/get/allExpenses