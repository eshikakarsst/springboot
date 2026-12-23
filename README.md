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
Import `Lab02.postman_collection.json` in Postman Desktop. Run in order on a fresh database. The collection saves both IDs automatically and includes intentional error cases. Manual equivalent below. Send JSON with Content-Type application/json. Use the actual generated IDs in place of 1.

1. POST `/api/profiles` (201):
```json
{"name":"Media Lab Lending Desk","email":"media-desk@example.test","summary":"Camera and audio equipment","tags":["media"]}
```
2. GET `/api/listings/by-owner/1` returns `[]` before the owner has equipment.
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
|GET base|200, array of DTOs|
|GET /1|200, single DTO|
|PUT /1 with full body above|200, replaces editable state, same id|
|PATCH /1 with `{"name":"New name"}`|200, only name changes; GET again to compare|
|GET /search?tag=missing|200, empty array|

Only listings have GET `/by-owner/{ownerId}`. Missing records or owners return 404, duplicate email (including changed case) returns 409, invalid bodies or blank search tags return 400.

## DTO decisions
Separate create and replace records require all editable fields. Patch records allow partial input. Explicit null means omitted on PATCH; an empty or all-null patch returns 400. For example `{"name":"Edited","tags":null}` keeps the previous tags. Supplying tags replaces the entire set. Tags are nonblank strings, 1–60 characters each, in a nonempty set. Names, descriptions, summaries and email are nonblank, up to 255 characters. Emails are validated and stored lowercase. Response records add the generated Long id. Writes cannot set id. A listing carries a positive ownerId, not a nested profile. The service resolves it to a real entity before saving.

## Verification
After building, run `python verify.py` with Python 3 and port 18082 free. This optional HTTP test starts the jar twice in one temporary directory, independently of your demo data. It checks both modules, exact DTO contents, owner queries, mixed-case and partial tags, PUT, PATCH, invalid input, duplicate emails and missing records. After restart it compares both saved DTOs and the owner lookup with the original data. See `verification.txt` for recorded results. Maven package builds the application; the HTTP checks are a separate step.

## Submission
Create an empty repository, replace the URL below, and run inside Lab02:
```sh
git init -b main
git add .
git commit -m "Complete Campus Equipment Lending Lab 02"
git remote add origin https://github.com/YOUR-USERNAME/campus-lab02.git
git push -u origin main
git rev-parse HEAD
git ls-remote origin refs/heads/main
```
Check the two full hashes match. Confirm instructor access. Enter your official full name, SST email, roll number, repository URL and full pushed commit hash in the [Lab 02 submission form](https://forms.gle/M1NUFd5hSbPWFdeH8).
