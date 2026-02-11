# AWS Deployment

Hệ thống triển khai lên AWS với 2 môi trường: **develop** và **production**.

## Cấu trúc

- `env/develop/` – cấu hình Terraform cho môi trường develop
- `env/production/` – cấu hình Terraform cho môi trường production
- `scripts/` – script hỗ trợ build, push image, deploy

## Dịch vụ AWS sử dụng

- **ECR**: Lưu Docker image
- **ECS Fargate**: Chạy container (microservice)
- **ALB**: Load balancer cho ECS
- **VPC**: Network (có thể dùng default VPC)

## Triển khai

1. Cài AWS CLI, Terraform, Docker.
2. Cấu hình AWS credentials: `aws configure`.
3. Vào thư mục env (develop hoặc production):
   - Copy `terraform.tfvars.example` → `terraform.tfvars`, điền biến.
   - `terraform init && terraform plan && terraform apply`
4. Build và push image theo hướng dẫn trong `../pipelines/README.md`.
