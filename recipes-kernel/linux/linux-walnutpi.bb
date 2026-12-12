SUMMARY = "WalnutPi ZeroW Official Kernel"
DESCRIPTION = "Official Linux kernel for WalnutPi ZeroW based on H618"
HOMEPAGE = "https://github.com/walnutpi/linux"

LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

SRC_URI = "git://github.com/walnutpi/linux.git;protocol=https;branch=6.1.31;destsuffix=git"
SRC_URI += "file://0001-uwe5622-source-relative-includes.patch"
SRC_URI += "file://0002-sun50i-cpufreq-use-int-prop-tokens.patch"
SRC_URI += "file://0003-uwe5622-unisocwcn-source-relative-includes.patch"

SRCREV = "30ff3fd5cf45417622b447a12e7a947402ffe34d"

COMPATIBLE_MACHINE = "^walnutpi-zerow$"

inherit kernel

INSANE_SKIP:${PN}-src += "buildpaths"

# 必须放在 inherit kernel 后面，否则会被 kernel.bbclass 覆盖
STAGING_KERNEL_DIR = "${UNPACKDIR}/git"

KERNEL_IMAGETYPE = "Image"

KERNEL_DEVICETREE = "allwinner/sun50i-h616-walnutpi-1b.dtb"

# 使用核桃派官方 defconfig（UWE5622 WiFi、AC200、显示/音频等板级配置都在里面）。
# 本版 kernel.bbclass 不认 KBUILD_DEFCONFIG，do_configure 只会对着已有 .config 跑
# olddefconfig，所以先把官方 defconfig 拷成 .config。
do_configure:prepend() {
    install -m 0644 ${S}/arch/arm64/configs/walnutpi1b_defconfig ${B}/.config
}

do_configure:append() {
    # 这些 RTL 老驱动引用了树里不存在的 sunxi_wlan_* 接口，编译/链接会失败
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
