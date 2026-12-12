SUMMARY = "Firmware files for WalnutPi ZeroW"
HOMEPAGE = "https://github.com/walnutpi/firmware"
DESCRIPTION = "Binary firmware blobs used by WalnutPi ZeroW Wi-Fi/Bluetooth hardware"

LICENSE = "Proprietary"
LIC_FILES_CHKSUM = "file://README.md;md5=4cac868992df76795b46512c89c5f8d6"

SRC_URI = "git://github.com/walnutpi/firmware.git;protocol=https;branch=main"
SRCREV = "43540450a49f36692b60509288f318229572a8f7"

inherit allarch

do_install() {
    install -d ${D}${nonarch_base_libdir}/firmware
    cp -r ${S}/. ${D}${nonarch_base_libdir}/firmware/
    rm -rf ${D}${nonarch_base_libdir}/firmware/.git
}

FILES:${PN} += "${nonarch_base_libdir}/firmware"
