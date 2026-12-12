SUMMARY = "WalnutPi ZeroW Official Kernel"
DESCRIPTION = "Official Linux kernel for WalnutPi ZeroW based on H618"
HOMEPAGE = "https://github.com/walnutpi/linux"

LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

SRC_URI = "git://github.com/walnutpi/linux.git;protocol=https;branch=6.1.31"

SRCREV = "30ff3fd5cf45417622b447a12e7a947402ffe34d"

COMPATIBLE_MACHINE = "^walnutpi-zerow$"

inherit kernel

# 必须放在 inherit kernel 后面，否则会被 kernel.bbclass 覆盖
S = "${UNPACKDIR}/linux-walnutpi-1.0"

KERNEL_IMAGETYPE = "Image"

KBUILD_DEFCONFIG = "walnutpi1b_defconfig"

KERNEL_DEVICETREE = ""
