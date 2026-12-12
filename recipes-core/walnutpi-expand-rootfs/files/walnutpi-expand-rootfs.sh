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

dev=/dev/mmcblk0
part=2
stamp=/var/lib/walnutpi/rootfs-expanded

[ -e "$stamp" ] && exit 0

# 1. 把分区表里的最后一个分区扩到磁盘末尾（start 不变，size 填满）
echo ", +" | sfdisk --force --no-reread -N "$part" "$dev"

# 2. 让内核重新读取分区大小（根分区正在使用中，用 BLKPG 在线更新）
partx -u "$dev"

# 3. 在线扩展 ext4 文件系统
resize2fs "${dev}p${part}"

mkdir -p "$(dirname "$stamp")"
touch "$stamp"
