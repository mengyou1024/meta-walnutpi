SUMMARY = "WalnutPi U-Boot Bootloader"
DESCRIPTION = "U-Boot bootloader for WalnutPi H616 boards"
HOMEPAGE = "https://github.com/walnutpi/u-boot"

LICENSE = "GPL-2.0-or-later"

LIC_FILES_CHKSUM = "file://Licenses/README;md5=2ca5f2c35c8cc335f0a19756634782f1"

SRC_URI = "git://github.com/walnutpi/u-boot.git;protocol=https;branch=v2024.01"

SRC_URI += "file://0001-pylibfdt-fix-swig-4.3.patch"
SRC_URI += "file://boot.cmd"
SRC_URI += "file://config.txt"

SRCREV = "ec694f137d8234fbd5c1ff6a99cecb252a7f418a"

B = "${WORKDIR}/build"

inherit deploy

DEPENDS += " \
    bc-native \
    bison-native \
    flex-native \
    dtc-native \
    swig-native \
    python3-setuptools-native \
    u-boot-tools-native \
    trusted-firmware-a \
"

COMPATIBLE_MACHINE = "^walnutpi-zerow$"

PACKAGE_ARCH = "${MACHINE_ARCH}"

UBOOT_MACHINE = "walnutpi_1b_defconfig"

UBOOT_BINARY = "u-boot.bin"

UBOOT_MAKE_TARGET = "all"
UBOOT_WALNUTPI_IMAGE = "u-boot-sunxi-with-spl.bin"

EXTRA_OEMAKE = " \
    CROSS_COMPILE=${TARGET_PREFIX} \
    ARCH=arm \
    HOSTCC='${BUILD_CC}' \
    HOSTCXX='${BUILD_CXX}' \
"

do_configure() {
    oe_runmake -C ${S} O=${B} ${UBOOT_MACHINE}
}

do_compile() {
    # 使用目标 GCC 的实际 sysroot 查找 libgcc
    LIBGCC=$(${TARGET_PREFIX}gcc \
        --sysroot=${RECIPE_SYSROOT} \
        -print-libgcc-file-name)

    if [ ! -f "$LIBGCC" ]; then
        bbfatal "Cannot find target libgcc: $LIBGCC"
    fi

    LIBGCC_DIR=$(dirname "$LIBGCC")

    bbnote "Target libgcc: $LIBGCC"
    bbnote "Target libgcc directory: $LIBGCC_DIR"

    BL31="${RECIPE_SYSROOT}/firmware/trusted-firmware-a/bl31.bin"

    if [ ! -f "$BL31" ]; then
        bbfatal "BL31 not found: $BL31"
    fi

    oe_runmake -C ${S} O=${B} \
        "BL31=${BL31}" \
        "PLATFORM_LIBGCC=-L${LIBGCC_DIR} -lgcc" \
        all

    uboot-mkimage -C none -A arm64 -T script \
        -d ${UNPACKDIR}/boot.cmd ${B}/boot.scr
}

do_install() {
    install -d ${D}/boot

    install -m 0644 \
        ${B}/${UBOOT_WALNUTPI_IMAGE} \
        ${D}/boot/${UBOOT_WALNUTPI_IMAGE}

    install -m 0644 ${B}/boot.scr ${D}/boot/boot.scr
    install -m 0644 ${UNPACKDIR}/config.txt ${D}/boot/config.txt
}

do_deploy() {
    install -d ${DEPLOYDIR}

    install -m 0644 \
        ${B}/${UBOOT_WALNUTPI_IMAGE} \
        ${DEPLOYDIR}/${UBOOT_WALNUTPI_IMAGE}

    install -m 0644 ${B}/boot.scr ${DEPLOYDIR}/boot.scr
    install -m 0644 ${UNPACKDIR}/config.txt ${DEPLOYDIR}/config.txt
}

addtask deploy after do_compile before do_build

FILES:${PN} += "/boot"