# PropSphere API & Route Reference Documentation

PropSphere is a multi-tenant PropTech SaaS platform connecting property owners, tenants, and agency administrators with integrated property moderation, multi-currency support, digital leases, maintenance ticketing, and relocation transport management.

---

## 1. Authentication & Session Endpoints

| Method | Endpoint | Access Role | Description | Parameters / Payload | Redirect / Response |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/` | Public | Application root gateway | None | Returns the sign-in page |
| `GET` | `/login` | Public | Renders sign-in portal | `error`, `logout`, `registered` | Returns `login.html` |
| `POST` | `/login` | Public | Authenticates user credentials | `username`, `password` | Redirects to role dashboard or `/login?error=true` |
| `GET` | `/signup` | Public | Renders registration portal | None | Returns `signup.html` |
| `POST` | `/signup` | Public | Registers a new Owner or Tenant | `username`, `password`, `role`, `phone` | Redirects to `/login?registered=true` |
| `POST` | `/logout` | Authenticated | Clears session & SecurityContext (CSRF token required) | None | Redirects to `/login?logout=true` |

---

## 2. SuperAdmin Management Endpoints (`/admin/**`)

> **Security Requirement**: Requires `ROLE_ADMIN` authentication. Unauthenticated requests are rejected.

### Dashboard & Analytics
| Method | Endpoint | Description | Query Parameters |
| :--- | :--- | :--- | :--- |
| `GET` | `/admin/dashboard` | Main SuperAdmin command center with platform metrics, revenue tracking, user lists, and moderation feeds. | `approved`, `rejected`, `settingsSaved`, `countryPreset`, `locationAdded`, `locationDeleted`, `transportRatesSaved`, `transportUpdated`, `flatDeleted`, `userDeleted` |

### Property Moderation & Curation
| Method | Endpoint | Parameters | Action |
| :--- | :--- | :--- | :--- |
| `POST` | `/admin/flat/{id}/approve` | `{id}` (Path) | Changes flat approval status to `APPROVED`. Listing becomes visible in tenant searches. |
| `POST` | `/admin/flat/{id}/reject` | `{id}` (Path), `reason` (Body) | Rejects property submission with feedback to owner. |
| `POST` | `/admin/flat/{id}/toggle-featured` | `{id}` (Path) | Toggles high-visibility `featured` badge on property. |
| `POST` | `/admin/flat/{id}/delete` | `{id}` (Path) | Permanently deletes property and associated image files. |

### Global Settings & White-Label Localization
| Method | Endpoint | Parameters | Action |
| :--- | :--- | :--- | :--- |
| `POST` | `/admin/settings` | `agencyName`, `country`, `commissionPercentage`, `defaultCurrency`, `currencySymbol`, `areaUnit`, `supportEmail` | Updates global branding, default currency, area metric, and agency commission rate. |
| `POST` | `/admin/country-preset` | `country` | Applies 1-click international presets (US, UK, UAE, Canada, Australia, etc.) adjusting currency, symbol, and metric units. |

### Regional Location Directory Management
| Method | Endpoint | Parameters | Action |
| :--- | :--- | :--- | :--- |
| `POST` | `/admin/location/add` | `cityName`, `stateOrRegion`, `country` | Adds a new operational city/metro to the platform directory. |
| `POST` | `/admin/location/{id}/toggle` | `{id}` (Path) | Toggles city active status on/off in search and filter dropdowns. |
| `POST` | `/admin/location/{id}/delete` | `{id}` (Path) | Removes city from regional directory. |

### Transport Fleet & Relocation Rates
| Method | Endpoint | Parameters | Action |
| :--- | :--- | :--- | :--- |
| `POST` | `/admin/transport/rates` | `baseSmall`, `baseMedium`, `baseLarge`, `workerRate`, `perKmRate`, `commission` | Updates moving truck pricing model, distance rates, and platform commission. |
| `POST` | `/admin/transport/{id}/status` | `{id}` (Path), `status`, `assignedPartner` | Updates booking dispatch status (`PENDING`, `CONFIRMED`, `ASSIGNED`, `COMPLETED`, `CANCELLED`). |

### User Governance
| Method | Endpoint | Parameters | Action |
| :--- | :--- | :--- | :--- |
| `POST` | `/admin/user/{id}/delete` | `{id}` (Path) | Deletes user account and cascades owned entities. |

---

## 3. Landlord & Property Owner Endpoints (`/owner/**`)

> **Security Requirement**: Requires `ROLE_OWNER` or `ROLE_ADMIN`.

| Method | Endpoint | Parameters | Action |
| :--- | :--- | :--- | :--- |
| `GET` | `/owner/dashboard` | `success`, `deleted`, `error` | Displays owner listings, booking statuses, tenant maintenance requests, and rental income summaries. |
| `POST` | `/owner/add-flat` | `title`, `location`, `rent`, `size`, `bedroom`, `washroom`, `currency`, `areaUnit`, `description`, `photos` (Multipart) | Submits new property listing with multi-image gallery upload. Placed in `PENDING_APPROVAL` queue. |
| `POST` | `/owner/flat/{id}/toggle-status` | `{id}` (Path) | Toggles listing status between `Available` and `Rented`. |
| `POST` | `/owner/flat/{id}/delete` | `{id}` (Path) | Deletes property owned by current session user. |

---

## 4. Tenant Discovery & Search Endpoints (`/tenant/**`)

> **Security Requirement**: Requires `ROLE_TENANT` or `ROLE_ADMIN`.

| Method | Endpoint | Parameters | Action |
| :--- | :--- | :--- | :--- |
| `GET` | `/tenant/search` | `leaseSigned` | Main tenant dashboard: active leases, open maintenance requests, and location quick search. |
| `GET` | `/tenant/results` | `location`, `maxRent`, `minSize`, `ticketCreated` | Filtered property catalogue with price sorting, specs, thumbnail galleries, and lease options. |

---

## 5. Digital Lease Agreement Endpoints (`/lease/**`)

> **Security Requirement**: Requires authenticated user.

| Method | Endpoint | Parameters | Action |
| :--- | :--- | :--- | :--- |
| `GET` | `/lease/view/{flatId}` | `{flatId}` (Path) | Previews digital lease agreement including monthly rent, 2x deposit calculation, and legal clauses. |
| `POST` | `/lease/sign/{flatId}` | `{flatId}` (Path) | Executes digital signature on lease, marks property `Rented`, and records active agreement. |

---

## 6. Maintenance & Issue Reporting Endpoints (`/maintenance/**`)

> **Security Requirement**: Requires authenticated user with active lease or property ownership.

| Method | Endpoint | Parameters | Action |
| :--- | :--- | :--- | :--- |
| `POST` | `/maintenance/create` | `flatId`, `title`, `description`, `priority` | Submits maintenance ticket for a leased property. |
| `POST` | `/maintenance/ticket/{id}/status` | `{id}` (Path), `status` | Updates ticket progress (`OPEN`, `IN_PROGRESS`, `RESOLVED`). |

---

## 7. Transport & Moving Relocation Endpoints (`/transport/**`)

> **Security Requirement**: Authenticated session required for booking and cancellation.

| Method | Endpoint | Parameters | Action |
| :--- | :--- | :--- | :--- |
| `GET` | `/transport` | `booked`, `ref` | Relocation booking hub with fare estimation and booking history. |
| `POST` | `/transport/calculate` | `size`, `workers`, `distanceKm` | Real-time moving cost calculator based on admin rate formulas. |
| `POST` | `/transport/book` | `customerName`, `customerPhone`, `customerEmail`, `pickupAddress`, `destinationAddress`, `movingDate`, `movingTimeSlot`, `truckSize`, `workersCount`, `estimatedDistanceKm`, `specialInstructions` | Dispatches moving truck relocation request with instant reference number. |
| `POST` | `/transport/cancel/{id}` | `{id}` (Path) | Cancels pending moving booking for session customer. |
