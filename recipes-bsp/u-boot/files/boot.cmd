setenv load_addr "0x45000000"
setenv rootdev "/dev/mmcblk0p2"
setenv rootfstype "ext4"
setenv consoleargs "console=ttyS0,115200"

if test -e ${devtype} ${devnum} ${prefix}config.txt; then
    load ${devtype} ${devnum} ${load_addr} ${prefix}config.txt
    env import -t ${load_addr} ${filesize}
fi

if test "${console_uart}" = "null"; then
    setenv consoleargs "console=/dev/null"
elif test "${console_uart}" = "uart1"; then
    setenv consoleargs "console=ttyS1,115200"
elif test "${console_uart}" = "uart2"; then
    setenv consoleargs "console=ttyS2,115200"
elif test "${console_uart}" = "uart3"; then
    setenv consoleargs "console=ttyS3,115200"
elif test "${console_uart}" = "uart4"; then
    setenv consoleargs "console=ttyS4,115200"
fi

part uuid mmc 0:1 partuuid
setenv bootargs "root=${rootdev} rootwait rw rootfstype=${rootfstype} net.ifnames=0 ${consoleargs} consoleblank=0 loglevel=3 ubootpart=${partuuid}"

load mmc 0:1 ${fdt_addr_r} sun50i-h616-walnutpi-1b.dtb
fdt addr ${fdt_addr_r}
fdt resize 65536

load mmc 0:1 ${kernel_addr_r} Image
booti ${kernel_addr_r} - ${fdt_addr_r}
