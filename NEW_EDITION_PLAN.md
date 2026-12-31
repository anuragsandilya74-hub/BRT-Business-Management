# BRT Business Pro – New Edition

This is the planning baseline for the rebuilt Android-first B. R. Treats business app.
The original `main` branch is preserved. Development is isolated on `brt-business-pro-new-edition`.

## Product goals
- Android-first app with a home-screen installable APK.
- Work offline; keep business records on device and provide backup/restore.
- Clear separation between Tiffin Service and Food Processing operations.
- Correct company branding: **B. R. Treats**.

## Modules
1. Dashboard
2. Customers and suppliers
3. Tiffin plans and orders
4. Invoices: Lunch, Dinner, and Lunch + Dinner together
5. Food-processing billing (including garlic peeling and ginger peeling)
6. Stock, purchases, and expenses
7. Reports and payment dues
8. PDF invoice / print / share
9. Backup and restore

## Invoice requirements
- Show B. R. Treats name and company logo.
- Customer name, phone, address, invoice number, date, service period.
- Meal type: Lunch / Dinner / Lunch + Dinner together.
- Amount, advance, paid, and balance due.
- Generate a readable PDF and support Android share/print.

## Build and release checklist
- Build a debug APK with GitHub Actions.
- Verify APK artifact exists and installs.
- Test invoice types, logo visibility, PDF generation, offline operation, and backup/restore.
- Do not replace the existing production APK until tests pass.

## Important
This file is a requirements baseline, not a claim that the app implementation or APK is complete.
