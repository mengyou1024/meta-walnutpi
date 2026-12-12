SUMMARY = "WalnutPi ZeroW Official Kernel"
DESCRIPTION = "Official Linux kernel for WalnutPi ZeroW based on H618"
HOMEPAGE = "https://github.com/walnutpi/linux"

LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

SRC_URI = "git://github.com/walnutpi/linux.git;protocol=https;branch=6.1.31;destsuffix=git"
SRC_URI += "file://0001-uwe5622-source-relative-includes.patch"
SRC_URI += "file://0002-sun50i-cpufreq-use-int-prop-tokens.patch"

SRCREV = "30ff3fd5cf45417622b447a12e7a947402ffe34d"

COMPATIBLE_MACHINE = "^walnutpi-zerow$"

inherit kernel

INSANE_SKIP:${PN}-src += "buildpaths"

# 必须放在 inherit kernel 后面，否则会被 kernel.bbclass 覆盖
STAGING_KERNEL_DIR = "${UNPACKDIR}/git"

KERNEL_IMAGETYPE = "Image"

KBUILD_DEFCONFIG = "walnutpi1b_defconfig"

KERNEL_DEVICETREE = "allwinner/sun50i-h616-walnutpi-1b.dtb"

do_configure:append() {
    ${S}/scripts/config --file ${B}/.config --enable MFD_AC200
    ${S}/scripts/config --file ${B}/.config --disable RTL8189FS
    ${S}/scripts/config --file ${B}/.config --disable RTL8189ES
    ${S}/scripts/config --file ${B}/.config --disable RTL8192EU
    ${S}/scripts/config --file ${B}/.config --disable RTL8723DU
    ${S}/scripts/config --file ${B}/.config --disable RTL8723DS
    ${S}/scripts/config --file ${B}/.config --disable RTL8822CS
    ${S}/scripts/config --file ${B}/.config --disable RTL8821CU
    ${S}/scripts/config --file ${B}/.config --disable 88XXAU
    oe_runmake -C ${S} O=${B} olddefconfig
}
