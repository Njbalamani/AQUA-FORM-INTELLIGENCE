#!/bin/sh
set -e
if [ ! -f /mosquitto/config/passwordfile.generated ]; then
  mosquitto_passwd -b -c /mosquitto/config/passwordfile.generated "${MQTT_USERNAME:-aquafarm_device}" "${MQTT_PASSWORD:-change-me}"
fi
cp /mosquitto/config/passwordfile.generated /mosquitto/config/passwordfile
exec /usr/sbin/mosquitto -c /mosquitto/config/mosquitto.conf
