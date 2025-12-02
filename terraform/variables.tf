variable "region" {
  description = "Default region for provider"
  type        = string
  default     = "ap-southeast-2"
}

variable "ami" {
  description = "Amazon machine image to use for ec2 instance"
  type        = string
  default     = "ami-010876b9ddd38475e"
}

variable "environment_name" {
  description = "Deployment environment (dev/staging/production)"
  type        = string
  default     = "dev"
}

variable "instance_type" {
  description = "ec2 instance type"
  type        = string
  default     = "t2.micro"
}

variable "app_name" {
    description = "Application name"
    type        = string
    default     = "api-ticket-ddd"
}

variable "key_name" {
  description = "Tên SSH keypair EC2"
  type       = string
  default = "240203"
}


