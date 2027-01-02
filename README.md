# Incredible India — travel commerce platform

A premium travel storefront for curated first-party India packages and selected third-party hotels, transport and experiences.

## Project layout
- `Html files/`, `CSS files/`, `JavaScript/`, `Images/`: storefront and customer-facing pages.
- `backend/`: Java 17 / Spring Boot API, PostgreSQL/Flyway migrations, Docker Compose and Razorpay integration.
- `.github/workflows/backend-ci.yml`: Maven package and storefront JavaScript syntax checks.

## Run the storefront
Serve the repository root using VS Code Live Server or another static HTTP server. Open `Html files/finalyear.html`. The API client defaults to `http://localhost:8080`; configure `window.TRAVEL_API_BASE` before loading `JavaScript/api-client.js` when deploying.

## Run the booking API
See [backend setup and API documentation](backend/README.md). In brief:
1. Install Java 17+, Maven 3.9+ and Docker.
2. In `backend/`, copy `.env.example` to `.env` and set local DB/JWT/Razorpay Test Mode values.
3. Run `docker compose up --build`.
4. Create a customer account through the storefront. Promote a verified operator account to ADMIN using the restricted SQL instruction in backend docs.
5. Publish own packages and partner inventory through the protected operations page at `Html files/admin.html`.

## Transaction and supplier boundaries
- Razorpay order creation, server-side signature and captured-amount verification, signed webhooks and retrying a pending order are implemented in the API.
- Only enable Test Mode until merchant onboarding, refund/cancellation policy, reconciliation and security review are complete.
- Partner products are separately typed and require operator confirmation after payment. Automated third-party hotel/transport bookings cannot be enabled until the supplier has been selected and has provided an approved API contract and credentials.

## Current status
The implementation is under review in [PR #3](https://github.com/Mahesh-Mahi24/Tourism-Website/pull/3). Do not deploy to production or enable live payments until the end-to-end checklist in the backend README has passed.

![image](https://github.com/user-attachments/assets/c13ab44b-a400-41bf-bde4-a8ab2c521c2c)
![image](https://github.com/user-attachments/assets/7ca7f1b0-fa92-44d2-97e1-523711be5d0c)
![image](https://github.com/user-attachments/assets/7118af4d-bd54-4108-96d1-31fe1ea5eae4)
![image](https://github.com/user-attachments/assets/57b05576-a8ff-475f-92ad-3f6b501f80e5)
![image](https://github.com/user-attachments/assets/81e146ee-8c57-439e-a30c-f4dbef0dcaa8)
![image](https://github.com/user-attachments/assets/a3b14fe7-3523-43cf-ba89-b44d5758d23a)
![image](https://github.com/user-attachments/assets/5e2e3d9b-21aa-4262-9446-372eac853162)
![image](https://github.com/user-attachments/assets/91155d55-7000-415f-8806-3ccecc4992b5)
![image](https://github.com/user-attachments/assets/9a6951bb-d97b-41c4-8a62-3d8fb933ef50)
![image](https://github.com/user-attachments/assets/fdae455c-c14c-47b0-99e1-929b3956e0f0)
![image](https://github.com/user-attachments/assets/4bf0eb01-1c4c-4396-be1c-30bed120e364)
