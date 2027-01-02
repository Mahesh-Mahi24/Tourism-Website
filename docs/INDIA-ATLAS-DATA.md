# India destination atlas — data and media notes

The atlas is a separate discovery page linked from the homepage. It contains **15 curated destination names for each of India's 28 states and 8 union territories (540 total)**. The list is a curated editorial starter set, not a claim that it exhausts every attraction.

## Media behaviour and uniqueness
- Destination cards request a matching Wikipedia REST summary thumbnail when available.
- The client tracks thumbnail URLs and will not assign the same image URL to two cards in the current page session. A place without a distinct thumbnail keeps its glass-gradient card.
- Each destination detail view creates its own YouTube search URL using the place and region. This is a search link, **not a verified, embedded video**. To embed a verified unique video per place, add a YouTube Data API integration, curate one approved video ID per destination, and run a duplicate-ID validation before publishing.
- Wikimedia Commons category links are provided as a route to additional photo sources. Confirm attribution and reuse licence before downloading/rehosting.

## Kaggle source datasets and limitations
1. Destinations: saketk511/travel-dataset-guide-to-indias-must-see-places
https://www.kaggle.com/datasets/saketk511/travel-dataset-guide-to-indias-must-see-places
This is a seed/reference source; it does not supply the 540 curated records in this atlas by itself.

2. Hotels: PromptCloudHQ/indian-hotels-on-goibibo
https://www.kaggle.com/datasets/PromptCloudHQ/indian-hotels-on-goibibo
The available mirror is historical (roughly 2016). Do not show those rows as current rates, current availability, or a bookable inventory.

3. Cab fares: Kaggle dataset titled Cab Fares & Surge Pricing in Cities (India).
Locate the dataset through Kaggle search and verify its owner/slug and licence before importing. Fare samples are estimates only; they do not prove a provider operates in a location or has a vehicle available.

Kaggle dataset terms and licences vary. Check each dataset's licence and attribution requirements before committing redistributed data to this repository.

## Optional local CSV imports
The detail view can read these optional files if you add them:
- data/india-hotels.csv: headers should include property_name,address,city,state,latitude,longitude,rating (extra columns are okay).
- data/india-cab-fares.csv: headers should include city,base_fare or city,fare (extra columns are okay).
The current UI matches available rows by region/place text only. It is a basic reference-data display, not a geospatial nearest-hotel calculation. Do not add raw Kaggle data until its licence is checked. No live supplier booking or cab dispatch is implemented by these files.

## Next integration steps
- Import only licensed Kaggle data; normalize its columns and include source, observation date and licence metadata.
- Geocode/validate hotel coordinates and calculate nearby matches by distance rather than text matching.
- Add a supplier hotel/cab API only after commercial access, credentials and booking/availability contracts are obtained.
- For videos, use YouTube Data API with a server-side key stored as a GitHub Actions secret (never commit or paste the key into source). Store curated video IDs in a destination-keyed file and reject duplicates during CI.
- Add browser tests for search, region filters, details, missing media and mobile layouts.