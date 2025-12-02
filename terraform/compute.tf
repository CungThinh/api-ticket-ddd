resource "aws_instance" "backend" {
  ami             = var.ami
  instance_type   = var.instance_type
  security_groups = [aws_security_group.instances.name]
  key_name        = "240203"

  tags = {
      Name = "${var.app_name}-${var.environment_name}-backend"
  }
}
