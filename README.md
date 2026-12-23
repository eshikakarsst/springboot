# Campus Equipment Lending — Lab 03

Two REST modules: lending desk profiles and individual equipment listings. No login or loan workflow is needed for this lab.

## Run
Install JDK 21 and Maven 3.9. Open a terminal in this directory. Check `mvn -v` uses Java 21. The first build needs internet access.

```sh
mvn clean package
java -jar target/campus-equipment-lending-1.0.jar
```

Alternatively run `CampusEquipmentLendingApplication` in your IDE. Open http://localhost:8080/ for API links or http://localhost:8080/api/profiles for the profile collection. H2 is an embedded relational database. No separate server or SQL scripts are needed. Spring updates the schema automatically. The file `data/lending.mv.db` is relative to the working directory. Stop with Ctrl+C and restart from the same folder to preserve data. For a fresh demo, stop the server and move the data directory to a backup location.

## Demo and request checklist
Import `Lab03.postman_collection.json` in Postman Desktop. Run the requests in order; the collection generates unique emails, saves generated IDs, and includes successful, validation, pagination, and error cases. Manual equivalent below. Send JSON with Content-Type application/json. Use the actual generated IDs in place of 1. Reuse a unique email for manual POST requests; duplicate email is correctly rejected with HTTP 409.

1. POST `/api/profiles` (201):
```json
{"name":"Media Lab Lending Desk","email":"media-desk@example.test","summary":"Camera and audio equipment","tags":["media"]}
```
2. GET `/api/listings/by-owner/1` returns an empty `content` array before the owner has equipment.
3. POST `/api/listings` (201):
```json
{"name":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}
```
4. GET `/api/profiles/search?tag=MeDiA`, `/api/listings/search?tag=CaMeRa`, then `/api/listings/by-owner/1`. The last two return the same camera. Searching `cam` alone does not match `camera`.

## Lab 03 pagination
The collection routes accept `page` (default `0`, minimum `0`) and `size` (default `10`, range `1`-`100`):

- `GET /api/profiles`
- `GET /api/profiles/search?tag=camera`
- `GET /api/listings`
- `GET /api/listings/search?tag=camera`
- `GET /api/listings/by-owner/{ownerId}`

Responses contain `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, and `last`. Invalid IDs, tags, and paging parameters return HTTP 400.

For **each** base path `/api/profiles` and `/api/listings`:

|Request relative to base|Result|
|---|---|
|POST base with full body above|201, DTO including generated id|
|GET base|200, page DTO with response DTOs in `content`|
|GET /1|200, single DTO|
|PUT /1 with full body above|200, replaces editable state, same id|
|PATCH /1 with `{"name":"New name"}`|200, only name changes; GET again to compare|
|GET /search?tag=missing|200, page DTO with empty `content`|

Only listings have GET `/by-owner/{ownerId}`. Missing records or owners return 404, duplicate email (including changed case) returns 409, invalid bodies or blank search tags return 400.

## DTO decisions
Create and replace requests require all editable values. PATCH accepts omitted fields as unchanged, rejects explicit `null` values, accepts `{}` as a valid no-op, and accepts `[]` to clear tags. Strings are trimmed before validation and storage. Names are 2–100 characters; profile summaries and listing descriptions are 5–1000 characters; emails are valid and at most 254 characters. Tags are arrays containing 0–10 nonblank values, each 1–40 characters after trimming. Emails are stored lowercase. Response records add the generated Long id. Writes cannot set id. A listing carries a positive `ownerId`; the service resolves it to an existing profile before saving.

## Verification
After building, run `python3 verify.py` with Python 3 and port 18082 free. This HTTP test starts the jar twice in a temporary directory, independently of your saved database. It checks both modules, long summaries/descriptions, trimmed input, tag-count and huge-page boundaries, validation details, owner queries, tag search, PUT, PATCH, duplicate emails, missing resources, and restart persistence. `mvn test` also exercises the safe 500 error response without exposing a test-only API route.

## Submission
Push the completed project to the existing repository. Verify the pushed commit and submit your details using the Lab 03 form:
```sh
git rev-parse HEAD
git ls-remote origin refs/heads/main
```
Check that the two full hashes match. Enter your official full name, SST email, roll number, repository URL (`https://github.com/eshikakarsst/springboot`), and full pushed commit hash in the [Lab 03 submission form](https://forms.gle/1PNFhnn17jXfssFX7).
