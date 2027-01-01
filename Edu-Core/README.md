# EduCore frontend

React + Vite frontend prototype built from the supplied EduCore frontend requirements, API documentation, official challenge brief, and visual references.

## Run locally

```powershell
npm install
npm run dev
```

The app opens at `http://localhost:5173`. During development, `/api` requests are proxied to `http://localhost:8080` by default. Set `VITE_API_PROXY_TARGET` in `.env.local` if the backend runs elsewhere. For a separately hosted API, set `VITE_API_BASE_URL`. Public catalogue screens show empty states when the backend has no published records; choose **Preview interface without backend** at `/admin/login` to explore admin screens without saving changes.

## Main routes

- `/` — home
- `/products` and `/products/:slug` — API catalogue search, filters, pagination, product options, pricing, and detail states when the API is configured
- `/services`, `/social-impact`, `/projects`, `/projects/:slug`, `/about`, `/contact` — public information, case studies, and contact preview
- `/order` — five-path intake flow with validation, review, and API submission
- `/track-order` — verified request tracking using the submitted reference and contact address
- `/faq`, `/privacy`, `/terms` — help and policy pages
- `/admin/login`, `/admin/*` — authentication and the admin workspace

Arabic and English are available in public routes and the admin workspace. Language preference survives refreshes.

## API integration boundaries

`src/lib/api.ts` centralizes the documented API calls. Public product search, filters, pagination, product details, FAQ, case studies, request submission, and verified request tracking use documented endpoints. Admin lists, details, supported create/update actions, status changes, and account operations use documented endpoints when signed in. The API currently exposes attachment upload only through an authenticated admin endpoint, so public request submission stops and explains the limitation when files are attached.

The API document does not define standalone pricing-rule CRUD or report-export endpoints. Pricing is previewed locally and configured through product records. Reports can export fetched, authorized request and quotation data to CSV in the browser. XLSX export remains unavailable. No product records, prices, stock levels, or pilot outcome metrics are fabricated.

## Build

```powershell
npm run build
```
