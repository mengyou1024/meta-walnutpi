SUMMARY = "WalnutPi ZeroW WiFi auto connect / hotspot setup"
DESCRIPTION = "Reads wifi.conf from the FAT32 boot partition on every boot: \
joins the configured wireless network, or starts a hotspot when there is no \
configuration."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://walnutpi-wifi \
    file://walnutpi-wifi.service \
    file://walnutpi-wifi.timer \
    file://wifi.conf.example \
"

S = "${UNPACKDIR}"

inherit systemd deploy

# 由定时器在开机后触发服务，module probe 再慢也不会阻塞登录
SYSTEMD_SERVICE:${PN} = "walnutpi-wifi.timer"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

RDEPENDS:${PN} = "wpa-supplicant wpa-supplicant-cli hostapd dnsmasq iw iproute2-ip walnutpi-firmware"

do_install() {
    install -d ${D}${sbindir}
    install -m 0755 ${UNPACKDIR}/walnutpi-wifi ${D}${sbindir}/walnutpi-wifi

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/walnutpi-wifi.service ${D}${systemd_system_unitdir}/
    install -m 0644 ${UNPACKDIR}/walnutpi-wifi.timer ${D}${systemd_system_unitdir}/
}

# wifi.conf.example 随 IMAGE_BOOT_FILES 一起放到 FAT32 boot 分区
do_deploy() {
    install -d ${DEPLOYDIR}
    install -m 0644 ${UNPACKDIR}/wifi.conf.example ${DEPLOYDIR}/wifi.conf.example
}
addtask deploy after do_install

FILES:${PN} += " \
    ${systemd_system_unitdir}/walnutpi-wifi.service \
    ${systemd_system_unitdir}/walnutpi-wifi.timer \
"
