# GCS Spring Boot Demo (Gradle)

Simple Spring Boot REST app demonstrating Google Cloud Storage (GCS) operations:
upload, download, list, delete, and signed URL generation.

## Run locally with service account key

1. Copy your GCP service account JSON key into the project root and rename it to `spring-gcs-sa-key.json`
   OR update `src/main/resources/application.properties` to point to your key file path.

2. Edit `src/main/resources/application.properties`:
   - `app.gcs.bucket` -> your bucket name
   - `app.gcs.project-id` -> your GCP project id
   - `app.gcs.credentials-file` -> path to your JSON key (optional). If empty, ADC or env var `GOOGLE_APPLICATION_CREDENTIALS` will be used.

3. Build and run:
   ```
   ./gradlew bootRun
   ```
   or
   ```
   gradle bootRun
   ```

4. Endpoints:
   - POST  /api/files/upload  (form field `file`)
   - GET   /api/files/list
   - GET   /api/files/download/{name}
   - DELETE /api/files/{name}
   - GET   /api/files/signed-url/{name}

## Notes
- **Do not** commit your real service account JSON to source control; add it to `.gitignore`.
- For production use Workload Identity / Cloud Run service accounts instead of JSON keys.
