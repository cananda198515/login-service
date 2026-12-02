#!/bin/bash
set -euo pipefail

if ! id loginservice >/dev/null 2>&1; then
  useradd --system --no-create-home --shell /usr/sbin/nologin loginservice
fi

install -d -o loginservice -g loginservice /opt/login-service

script_dir=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
install -m 0644 "${script_dir}/../deploy/login-service.service" /etc/systemd/system/login-service.service
chown -R loginservice:loginservice /opt/login-service

systemctl daemon-reload
systemctl enable login-service
systemctl restart login-service
