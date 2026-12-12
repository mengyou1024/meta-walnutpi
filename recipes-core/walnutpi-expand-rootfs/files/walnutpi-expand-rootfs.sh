#!/bin/sh
#
# 首次启动时把 rootfs 分区扩展到整块 SD 卡
#
# wic 生成的镜像里 rootfs 分区大小只等于文件系统内容大小，
# 剩余空间在分区表里是未分配的，这里把最后一个分区扩到磁盘末尾。
#
set -e

PATH=/usr/sbin:/usr/bin:/sbin:/bin
export PATH

stamp=/var/lib/walnutpi/rootfs-expanded

[ -e "$stamp" ] && exit 0

# 根分区所在设备不能写死：板载 WiFi SDIO 会占用 mmc0，SD 卡可能是 mmcblk1。
# 用 /proc/self/mountinfo 里的 major:minor 到 /sys/dev/block 反查真实设备。
root_mm=$(awk '$5 == "/" { print $3; exit }' /proc/self/mountinfo)
part_dir=$(readlink -f "/sys/dev/block/${root_mm}" 2>/dev/null)
part=$(cat "${part_dir}/partition" 2>/dev/null || true)
dev="/dev/$(basename "$(dirname "$part_dir")")"
partdev="/dev/$(basename "$part_dir")"

if [ -z "$part" ] || [ ! -b "$dev" ] || [ ! -b "$partdev" ]; then
	echo "walnutpi-expand-rootfs: cannot resolve root block device" >&2
	exit 1
fi

echo "walnutpi-expand-rootfs: expanding ${partdev} on ${dev}"

# 1. 把分区表里的最后一个分区扩到磁盘末尾（start 不变，size 填满）
echo ", +" | sfdisk --force --no-reread -N "$part" "$dev"

# 2. 让内核重新读取分区大小（根分区正在使用中，用 BLKPG 在线更新）
partx -u "$dev"

# 3. 在线扩展 ext4 文件系统
resize2fs "$partdev"

mkdir -p "$(dirname "$stamp")"
touch "$stamp"
