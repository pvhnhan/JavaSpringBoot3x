# CI/CD Pipelines

Pipeline cho 2 môi trường: **develop** và **production**.

## Cấu trúc

- Workflow GitHub Actions thực thi nằm tại **`.github/workflows/`** (repo root):
  - `build-and-test.yml` – workflow dùng chung (build + test)
  - `develop.yml` – push nhánh `develop`
  - `production.yml` – push nhánh `main` hoặc chạy tay
- `devops/pipelines/github-actions/` – bản mẫu/tham khảo tương ứng
- `scripts/` – script dùng chung (build, test, push image) nếu cần

## Luồng Develop

- Khi push/merge vào nhánh `develop`:
  - Build, chạy test
  - Build Docker image, push lên ECR (repository develop)
  - Deploy lên ECS cluster develop (rolling update)

## Luồng Production

- Khi tạo release hoặc merge vào `main`:
  - Build, chạy test, security scan
  - Build Docker image, tag version, push ECR (repository production)
  - Deploy lên ECS cluster production (manual approval tùy cấu hình)

## Cấu hình cần thiết

- AWS credentials (Access Key) trong GitHub Secrets: `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`, `AWS_REGION`
- ECR repository URL: `ECR_REGISTRY` hoặc dùng `aws account id.dkr.ecr.region.amazonaws.com`
