SUMMARY = "First boot expansion of the root filesystem to fill the SD card"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://walnutpi-expand-rootfs.sh \
    file://walnutpi-expand-rootfs.service \
"

S = "${UNPACKDIR}"

inherit systemd

SYSTEMD_SERVICE:${PN} = "walnutpi-expand-rootfs.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

RDEPENDS:${PN} = "e2fsprogs-resize2fs util-linux-sfdisk util-linux-partx"

do_install() {
    install -d ${D}${sbindir}
    install -m 0755 ${UNPACKDIR}/walnutpi-expand-rootfs.sh ${D}${sbindir}/walnutpi-expand-rootfs

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/walnutpi-expand-rootfs.service ${D}${systemd_system_unitdir}/
}

FILES:${PN} += "${systemd_system_unitdir}/walnutpi-expand-rootfs.service"
