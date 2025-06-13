"""Earthquake data ingestion from USGS API into MongoDB."""
import requests
import pymongo
from datetime import datetime

USGS_API = "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/2.5_month.geojson"
MONGO_URI = "mongodb://localhost:27017/"
DB_NAME = "earthquake_db"


def fetch_earthquakes():
    response = requests.get(USGS_API)
    response.raise_for_status()
    return response.json()["features"]


def transform_earthquake(feature):
    props = feature["properties"]
    coords = feature["geometry"]["coordinates"]
    return {
        "title": props.get("title"),
        "magnitude": props.get("mag"),
        "place": props.get("place"),
        "time": datetime.fromtimestamp(props["time"] / 1000),
        "longitude": coords[0],
        "latitude": coords[1],
        "depth": coords[2],
        "tsunami": props.get("tsunami", 0),
        "ingested_at": datetime.utcnow(),
    }


def load_to_mongodb(records):
    client = pymongo.MongoClient(MONGO_URI)
    db = client[DB_NAME]
    collection = db["earthquakes"]
    if records:
        result = collection.insert_many(records)
        print(f"Inserted {len(result.inserted_ids)} records")
    client.close()


def main():
    raw = fetch_earthquakes()
    transformed = [transform_earthquake(f) for f in raw]
    load_to_mongodb(transformed)
    print(f"Processed {len(transformed)} earthquakes")


if __name__ == "__main__":
    main()
