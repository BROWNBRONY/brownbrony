```bash
# ==================== 87. 安装并核对存储实验工具 ====================
# 进入 root Shell，安装 RAID、LVM、XFS 和配额工具，核对版本。
brown@myvis0612:~$ sudo -i
root@myvis0612:~# apt update
root@myvis0612:~# apt install -y \
>     mdadm \
>     lvm2 \
>     xfsprogs \
>     quota \
>     util-linux \
>     rsync
root@myvis0612:~# mdadm --version
onmdadm - v4.5 - 2025-12-16 - Ubuntu 4.5-5ubuntu1.1
root@myvis0612:~# lvm version
  LVM version:     2.03.31(2) (2025-02-27)
  Library version: 1.02.205 (2025-02-27)
  Driver version:  4.50.0
  Configuration:   ./configure --build=x86_64-linux-gnu --prefix=/usr --includedir=${prefix}/include --mandir=${prefix}/share/man --infodir=${prefix}/share/info --sysconfdir=/etc --localstatedir=/var --disable-option-checking --disable-silent-rules --libdir=${prefix}/lib/x86_64-linux-gnu --runstatedir=/run --disable-maintainer-mode --disable-dependency-tracking --enable-write_install --prefix=/usr --exec-prefix=/usr --with-usrlibdir=/usr/lib/x86_64-linux-gnu --with-optimisation=-O2 --with-cache=internal --with-device-uid=0 --with-device-gid=6 --with-device-mode=0660 --with-default-pid-dir=/run --with-default-run-dir=/run/lvm --with-default-locking-dir=/run/lock/lvm --with-thin=internal --with-thin-check=/usr/sbin/thin_check --with-thin-dump=/usr/sbin/thin_dump --with-thin-repair=/usr/sbin/thin_repair --enable-applib --enable-blkid_wiping --enable-cmdlib --enable-dmeventd --enable-editline --enable-lvmlockd-dlm --enable-lvmlockd-sanlock --enable-lvmpolld --enable-notify-dbus --enable-pkgconfig --enable-udev_rules --enable-udev_sync --enable-write_install --disable-readline
root@myvis0612:~# mkfs.xfs -V
mkfs.xfs version 6.18.0
root@myvis0612:~# losetup --version
losetup from util-linux 2.41.3

# ==================== 88. 创建稀疏镜像并关联 Loop 设备 ====================
# 用 truncate 创建不同容量的模拟磁盘，把镜像名与设备路径写入 loops.env，再用 labdev 按名称查询。
root@myvis0612:~# mkdir -p /var/tmp/unit14-lab
root@myvis0612:~# mkdir -p /mnt/unit14-lab
root@myvis0612:~# chmod 700 /var/tmp/unit14-lab
root@myvis0612:~# cd /var/tmp/unit14-lab
root@myvis0612:/var/tmp/unit14-lab# mkdir -p devices
root@myvis0612:/var/tmp/unit14-lab# for name in raid-a raid-b raid-c raid-d raid-spare; do
>     truncate -s 320M "devices/${name}.img"
> done
root@myvis0612:/var/tmp/unit14-lab# for name in lvm-a lvm-b lvm-c lvm-d; do
>     truncate -s 320M "devices/${name}.img"
> done
root@myvis0612:/var/tmp/unit14-lab# truncate -s 512M devices/lvm-extra.img
root@myvis0612:/var/tmp/unit14-lab# for name in combo-a combo-b combo-c combo-d combo-e; do
>     truncate -s 1500M "devices/${name}.img"
> done
root@myvis0612:/var/tmp/unit14-lab# truncate -s 2G devices/stratis-a.img
root@myvis0612:/var/tmp/unit14-lab# truncate -s 2G devices/stratis-b.img
root@myvis0612:/var/tmp/unit14-lab# truncate -s 1G devices/quota.img
root@myvis0612:/var/tmp/unit14-lab# for file in /var/tmp/unit14-lab/devices/*.img; do
>     name=$(basename "$file" .img)
>     dev=$(losetup --find --show "$file")
>
>     printf '%s=%s\n' "$name" "$dev" \
>         >> /var/tmp/unit14-lab/loops.env
> done
root@myvis0612:/var/tmp/unit14-lab# cat /var/tmp/unit14-lab/loops.env
combo-a=/dev/loop6
combo-b=/dev/loop7
combo-c=/dev/loop8
combo-d=/dev/loop9
combo-e=/dev/loop10
lvm-a=/dev/loop11
lvm-b=/dev/loop12
lvm-c=/dev/loop13
lvm-d=/dev/loop14
lvm-extra=/dev/loop15
quota=/dev/loop16
raid-a=/dev/loop17
raid-b=/dev/loop18
raid-c=/dev/loop19
raid-d=/dev/loop20
raid-spare=/dev/loop21
stratis-a=/dev/loop22
stratis-b=/dev/loop23
root@myvis0612:/var/tmp/unit14-lab# labdev() {
>     grep "^$1=" /var/tmp/unit14-lab/loops.env \
>         | cut -d= -f2
> }
root@myvis0612:/var/tmp/unit14-lab# labdev raid-a
/dev/loop17
root@myvis0612:/var/tmp/unit14-lab# du -h /var/tmp/unit14-lab/devices/
4.0K    /var/tmp/unit14-lab/devices/

# ==================== 89. 创建四盘 RAID5 并配置热备盘 ====================
# 四个活动成员组成 RAID5，第五个设备作为热备。检查阵列状态和成员角色。
root@myvis0612:/var/tmp/unit14-lab# RAID_A=$(labdev raid-a)
root@myvis0612:/var/tmp/unit14-lab# RAID_B=$(labdev raid-b)
root@myvis0612:/var/tmp/unit14-lab# RAID_C=$(labdev raid-c)
root@myvis0612:/var/tmp/unit14-lab# RAID_D=$(labdev raid-d)
root@myvis0612:/var/tmp/unit14-lab# RAID_SPARE=$(labdev raid-spare)
root@myvis0612:/var/tmp/unit14-lab# mdadm --create /dev/md/unit14raid \
>     --metadata=1.2 \
>     --level=5 \
>     --raid-devices=4 \
>     --spare-devices=1 \
>     --chunk=256 \
>     "$RAID_A" \
>     "$RAID_B" \
>     "$RAID_C" \
>     "$RAID_D" \
>     "$RAID_SPARE" \
>     --run
mdadm: array /dev/md/unit14raid started.
root@myvis0612:/var/tmp/unit14-lab# cat /proc/mdstat
Personalities : [raid4] [raid5] [raid6]
md127 : active raid5 loop20[5] loop21[4](S) loop19[2] loop18[1] loop17[0]
      979968 blocks super 1.2 level 5, 256k chunk, algorithm 2 [4/4] [UUUU]

unused devices: <none>
root@myvis0612:/var/tmp/unit14-lab# mdadm --detail /dev/md/unit14raid
/dev/md/unit14raid:
           Version : 1.2
     Creation Time : Sat Dec  5 09:36:09 2026
        Raid Level : raid5
        Array Size : 979968 (957.00 MiB 1003.49 MB)
     Used Dev Size : 326656 (319.00 MiB 334.50 MB)
      Raid Devices : 4
     Total Devices : 5
       Persistence : Superblock is persistent

       Update Time : Sat Dec  5 09:36:13 2026
             State : clean
    Active Devices : 4
   Working Devices : 5
    Failed Devices : 0
     Spare Devices : 1

            Layout : left-symmetric
        Chunk Size : 256K

Consistency Policy : resync

              Name : myvis0612:unit14raid  (local to host myvis0612)
              UUID : 938dda32:4529909a:0a7d5ec8:a96d7817
            Events : 18

    Number   Major   Minor   RaidDevice State
       0       7       17        0      active sync   /dev/loop17
       1       7       18        1      active sync   /dev/loop18
       2       7       19        2      active sync   /dev/loop19
       5       7       20        3      active sync   /dev/loop20

       4       7       21        -      spare   /dev/loop21

# ==================== 90. 在 RAID5 上创建 XFS 并验证读写 ====================
# 格式化阵列并挂载，写入测试文件后检查文件系统和读回内容。
root@myvis0612:/var/tmp/unit14-lab# mkfs.xfs -f \
>     -d su=256k,sw=3 \
>     /dev/md/unit14raid
meta-data=/dev/md/unit14raid     isize=512    agcount=8, agsize=30656 blks
         =                       sectsz=512   attr=2, projid32bit=1
         =                       crc=1        finobt=1, sparse=1, rmapbt=1
         =                       reflink=1    bigtime=1 inobtcount=1 nrext64=1
         =                       exchange=0   metadir=0
data     =                       bsize=4096   blocks=244992, imaxpct=25
         =                       sunit=64     swidth=192 blks
naming   =version 2              bsize=4096   ascii-ci=0, ftype=1, parent=0
log      =internal log           bsize=4096   blocks=16384, version=2
         =                       sectsz=512   sunit=64 blks, lazy-count=1
realtime =none                   extsz=4096   blocks=0, rtextents=0
         =                       rgcount=0    rgsize=0 extents
         =                       zoned=0      start=0 reserved=0
root@myvis0612:/var/tmp/unit14-lab# mkdir -p /mnt/unit14-lab/raid
root@myvis0612:/var/tmp/unit14-lab# mount /dev/md/unit14raid /mnt/unit14-lab/raid
root@myvis0612:/var/tmp/unit14-lab# echo "RAID5 test data" \
>     > /mnt/unit14-lab/raid/raid-test.txt
root@myvis0612:/var/tmp/unit14-lab# sync
root@myvis0612:/var/tmp/unit14-lab# df -hT /mnt/unit14-lab/raid
Filesystem     Type  Size  Used Avail Use% Mounted on
/dev/md127     xfs   893M   50M  844M   6% /mnt/unit14-lab/raid
root@myvis0612:/var/tmp/unit14-lab# xfs_info /mnt/unit14-lab/raid
meta-data=/dev/md127             isize=512    agcount=8, agsize=30656 blks
         =                       sectsz=512   attr=2, projid32bit=1
root@myvis0612:/var/tmp/unit14-lab# cat /mnt/unit14-lab/raid/raid-test.txt
RAID5 test data

# ==================== 91. 模拟 RAID 成员故障并核对热备接替 ====================
# 标记故障后仍能读回数据。移除并重新加入 loop17 后，loop21 接替活动成员位置，loop17 成为热备。
root@myvis0612:/var/tmp/unit14-lab# mdadm --manage /dev/md/unit14raid \
>     --fail "$RAID_A"
root@myvis0612:/var/tmp/unit14-lab# cat /proc/mdstat
Personalities : [raid4] [raid5] [raid6]
md127 : active raid5 loop20[5] loop21[4] loop19[2] loop18[1] loop17[0](F)
      979968 blocks super 1.2 level 5, 256k chunk, algorithm 2 [4/4] [UUUU]

unused devices: <none>
root@myvis0612:/var/tmp/unit14-lab# cat /mnt/unit14-lab/raid/raid-test.txt
RAID5 test data
root@myvis0612:/var/tmp/unit14-lab# mdadm --manage /dev/md/unit14raid \
>     --remove "$RAID_A"
mdadm: hot removed /dev/loop17 from /dev/md/unit14raid
root@myvis0612:/var/tmp/unit14-lab# mdadm --manage /dev/md/unit14raid \
>     --add "$RAID_A"
mdadm: added /dev/loop17
root@myvis0612:/var/tmp/unit14-lab# watch -n 2 cat /proc/mdstat
root@myvis0612:/var/tmp/unit14-lab# mdadm --detail /dev/md/unit14raid
/dev/md/unit14raid:
    Number   Major   Minor   RaidDevice State
       4       7       21        0      active sync   /dev/loop21
       1       7       18        1      active sync   /dev/loop18
       2       7       19        2      active sync   /dev/loop19
       5       7       20        3      active sync   /dev/loop20

       6       7       17        -      spare   /dev/loop17

# ==================== 92. 创建 LVM 物理卷、卷组和逻辑卷 ====================
# 用四个物理卷建立 myvg，物理区段大小为 16 MiB。请求的 500 MiB 向上取整为 512 MiB。
root@myvis0612:/var/tmp/unit14-lab# LVM_A=$(labdev lvm-a)
root@myvis0612:/var/tmp/unit14-lab# LVM_B=$(labdev lvm-b)
root@myvis0612:/var/tmp/unit14-lab# LVM_C=$(labdev lvm-c)
root@myvis0612:/var/tmp/unit14-lab# LVM_D=$(labdev lvm-d)
root@myvis0612:/var/tmp/unit14-lab# pvcreate "$LVM_A" "$LVM_B" "$LVM_C" "$LVM_D"
  Physical volume "/dev/loop11" successfully created.
  Physical volume "/dev/loop12" successfully created.
  Physical volume "/dev/loop13" successfully created.
  Physical volume "/dev/loop14" successfully created.
root@myvis0612:/var/tmp/unit14-lab# pvs
  PV          VG Fmt  Attr PSize   PFree
  /dev/loop11    lvm2 ---  320.00m 320.00m
  /dev/loop12    lvm2 ---  320.00m 320.00m
  /dev/loop13    lvm2 ---  320.00m 320.00m
  /dev/loop14    lvm2 ---  320.00m 320.00m
root@myvis0612:/var/tmp/unit14-lab# vgcreate -s 16M myvg \
>     "$LVM_A" \
>     "$LVM_B" \
>     "$LVM_C" \
>     "$LVM_D"
  Volume group "myvg" successfully created
root@myvis0612:/var/tmp/unit14-lab# vgs
  VG   #PV #LV #SN Attr   VSize  VFree
  myvg   4   0   0 wz--n- <1.19g <1.19g
root@myvis0612:/var/tmp/unit14-lab# lvcreate -L 500M -n mylv myvg
  Rounding up size to full physical extent 512.00 MiB
  Logical volume "mylv" created.
root@myvis0612:/var/tmp/unit14-lab# lvs
  LV   VG   Attr       LSize   Pool Origin Data%  Meta%  Move Log Cpy%Sync Convert
  mylv myvg -wi-a----- 512.00m
root@myvis0612:/var/tmp/unit14-lab# lvscan
  ACTIVE            '/dev/myvg/mylv' [512.00 MiB] inherit

# ==================== 93. 挂载 LVM 并在线扩展 XFS ====================
# 先把额外物理卷加入卷组。第一次分两步扩大逻辑卷和文件系统，第二次用 lvextend -r 一并扩至 896 MiB。
root@myvis0612:/var/tmp/unit14-lab# mkfs.xfs -f /dev/myvg/mylv
meta-data=/dev/myvg/mylv         isize=512    agcount=4, agsize=32768 blks
root@myvis0612:/var/tmp/unit14-lab# mkdir -p /mnt/unit14-lab/lvm
root@myvis0612:/var/tmp/unit14-lab# mount /dev/myvg/mylv /mnt/unit14-lab/lvm
root@myvis0612:/var/tmp/unit14-lab# echo "LVM initial data" \
>     > /mnt/unit14-lab/lvm/lvm-test.txt
root@myvis0612:/var/tmp/unit14-lab# sync
root@myvis0612:/var/tmp/unit14-lab# df -hT /mnt/unit14-lab/lvm
Filesystem            Type  Size  Used Avail Use% Mounted on
/dev/mapper/myvg-mylv xfs   448M   35M  414M   8% /mnt/unit14-lab/lvm
root@myvis0612:/var/tmp/unit14-lab# LVM_EXTRA=$(labdev lvm-extra)
root@myvis0612:/var/tmp/unit14-lab# pvcreate "$LVM_EXTRA"
  Physical volume "/dev/loop15" successfully created.
root@myvis0612:/var/tmp/unit14-lab# vgextend myvg "$LVM_EXTRA"
  Volume group "myvg" successfully extended
root@myvis0612:/var/tmp/unit14-lab# vgs
  VG   #PV #LV #SN Attr   VSize VFree
  myvg   5   1   0 wz--n- 1.67g 1.17g
root@myvis0612:/var/tmp/unit14-lab# lvextend -L +256M /dev/myvg/mylv
  Size of logical volume myvg/mylv changed from 512.00 MiB (32 extents) to 768.00 MiB (48 extents).
  Logical volume myvg/mylv successfully resized.
root@myvis0612:/var/tmp/unit14-lab# lvs /dev/myvg/mylv
  LV   VG   Attr       LSize   Pool Origin Data%  Meta%  Move Log Cpy%Sync Convert
  mylv myvg -wi-ao---- 768.00m
root@myvis0612:/var/tmp/unit14-lab# df -hT /mnt/unit14-lab/lvm
Filesystem            Type  Size  Used Avail Use% Mounted on
/dev/mapper/myvg-mylv xfs   448M   35M  414M   8% /mnt/unit14-lab/lvm
root@myvis0612:/var/tmp/unit14-lab# xfs_growfs /mnt/unit14-lab/lvm
meta-data=/dev/mapper/myvg-mylv  isize=512    agcount=4, agsize=32768 blks
data blocks changed from 131072 to 196608
root@myvis0612:/var/tmp/unit14-lab# df -hT /mnt/unit14-lab/lvm
Filesystem            Type  Size  Used Avail Use% Mounted on
/dev/mapper/myvg-mylv xfs   704M   40M  665M   6% /mnt/unit14-lab/lvm
root@myvis0612:/var/tmp/unit14-lab# lvextend -r -L +128M /dev/myvg/mylv
  File system xfs found on myvg/mylv mounted at /mnt/unit14-lab/lvm.
  Size of logical volume myvg/mylv changed from 768.00 MiB (48 extents) to 896.00 MiB (56 extents).
  Extending file system xfs to 896.00 MiB (939524096 bytes) on myvg/mylv...
xfs_growfs /dev/myvg/mylv
root@myvis0612:/var/tmp/unit14-lab# df -hT /mnt/unit14-lab/lvm
Filesystem            Type  Size  Used Avail Use% Mounted on
/dev/mapper/myvg-mylv xfs   832M   43M  790M   6% /mnt/unit14-lab/lvm
root@myvis0612:/var/tmp/unit14-lab# du -h /mnt/unit14-lab/lvm
4.0K    /mnt/unit14-lab/lvm

# ==================== 94. 在五盘 RAID5 上叠加 LVM ====================
# 用组合阵列创建物理卷和 raidvg，将全部空闲区段分配给 raidlv。挂载 XFS 后核对容量并读回文件。
root@myvis0612:/var/tmp/unit14-lab# COMBO_A=$(labdev combo-a)
root@myvis0612:/var/tmp/unit14-lab# COMBO_B=$(labdev combo-b)
root@myvis0612:/var/tmp/unit14-lab# COMBO_C=$(labdev combo-c)
root@myvis0612:/var/tmp/unit14-lab# COMBO_D=$(labdev combo-d)
root@myvis0612:/var/tmp/unit14-lab# COMBO_E=$(labdev combo-e)
root@myvis0612:/var/tmp/unit14-lab# mdadm --create /dev/md/unit14combo \
>     --metadata=1.2 \
>     --level=5 \
>     --raid-devices=5 \
>     --chunk=256 \
>     "$COMBO_A" \
>     "$COMBO_B" \
>     "$COMBO_C" \
>     "$COMBO_D" \
>     "$COMBO_E" \
>     --run
mdadm: array /dev/md/unit14combo started.
root@myvis0612:/var/tmp/unit14-lab# cat /proc/mdstat
Personalities : [raid4] [raid5] [raid6]
md126 : active raid5 loop10[5] loop9[3] loop8[2] loop7[1] loop6[0]
      6135808 blocks super 1.2 level 5, 256k chunk, algorithm 2 [5/4] [UUUU_]
      [========>............]  recovery = 43.7% (671132/1533952) finish=0.1min speed=74570K/sec

md127 : active raid5 loop17[6](S) loop20[5] loop21[4] loop19[2] loop18[1]
      979968 blocks super 1.2 level 5, 256k chunk, algorithm 2 [4/4] [UUUU]

unused devices: <none>
root@myvis0612:/var/tmp/unit14-lab# pvcreate /dev/md/unit14combo
  Physical volume "/dev/md/unit14combo" successfully created.
root@myvis0612:/var/tmp/unit14-lab# vgcreate raidvg /dev/md/unit14combo
  Volume group "raidvg" successfully created
root@myvis0612:/var/tmp/unit14-lab# lvcreate -l 100%FREE -n raidlv raidvg
  Logical volume "raidlv" created.
root@myvis0612:/var/tmp/unit14-lab# lvs -a -o +devices
  LV     VG     Attr       LSize   Pool Origin Data%  Meta%  Move Log Cpy%Sync Convert Devices
  mylv   myvg   -wi-ao---- 896.00m                                                     /dev/loop11(0)
  mylv   myvg   -wi-ao---- 896.00m                                                     /dev/loop12(0)
  mylv   myvg   -wi-ao---- 896.00m                                                     /dev/loop13(0)
  raidlv raidvg -wi-a-----  <5.85g                                                     /dev/md126(0)
root@myvis0612:/var/tmp/unit14-lab# mkfs.xfs -f /dev/raidvg/raidlv
meta-data=/dev/raidvg/raidlv     isize=512    agcount=8, agsize=191616 blks
root@myvis0612:/var/tmp/unit14-lab# mkdir -p /mnt/unit14-lab/raid-lvm
root@myvis0612:/var/tmp/unit14-lab# mount /dev/raidvg/raidlv /mnt/unit14-lab/raid-lvm
root@myvis0612:/var/tmp/unit14-lab# echo "RAID plus LVM data" \
>     > /mnt/unit14-lab/raid-lvm/combined-test.txt
root@myvis0612:/var/tmp/unit14-lab# sync
root@myvis0612:/var/tmp/unit14-lab# df -hT /mnt/unit14-lab/raid-lvm
Filesystem                Type  Size  Used Avail Use% Mounted on
/dev/mapper/raidvg-raidlv xfs   5.8G  147M  5.7G   3% /mnt/unit14-lab/raid-lvm
root@myvis0612:/var/tmp/unit14-lab# cat /mnt/unit14-lab/raid-lvm/combined-test.txt
RAID plus LVM data
root@myvis0612:/var/tmp/unit14-lab# lvs -a -o +devices
  LV     VG     Attr       LSize   Pool Origin Data%  Meta%  Move Log Cpy%Sync Convert Devices
  mylv   myvg   -wi-ao---- 896.00m                                                     /dev/loop11(0)
  mylv   myvg   -wi-ao---- 896.00m                                                     /dev/loop12(0)
  mylv   myvg   -wi-ao---- 896.00m                                                     /dev/loop13(0)
  raidlv raidvg -wi-ao----  <5.85g                                                     /dev/md126(0)

# ==================== 95. 检查 Stratis 和 VDO 工具可用性 ====================
# 当前软件源未找到 Stratis 软件包。LVM 帮助列出 VDO 选项，随后检查 vdostats 命令和已加载的 kvdo 模块。
root@myvis0612:/var/tmp/unit14-lab# apt-cache policy stratisd stratis-cli
N: Unable to locate package stratisd
N: Unable to locate package stratis-cli
root@myvis0612:/var/tmp/unit14-lab# apt install -y stratisd stratis-cli
Error: Unable to locate package stratisd
Error: Unable to locate package stratis-cli
root@myvis0612:/var/tmp/unit14-lab# lvm version
  LVM version:     2.03.31(2) (2025-02-27)
  Library version: 1.02.205 (2025-02-27)
  Driver version:  4.50.0
  Configuration:   ./configure --build=x86_64-linux-gnu --prefix=/usr --includedir=${prefix}/include --mandir=${prefix}/share/man --infodir=${prefix}/share/info --sysconfdir=/etc --localstatedir=/var --disable-option-checking --disable-silent-rules --libdir=${prefix}/lib/x86_64-linux-gnu --runstatedir=/run --disable-maintainer-mode --disable-dependency-tracking --enable-write_install --prefix=/usr --exec-prefix=/usr --with-usrlibdir=/usr/lib/x86_64-linux-gnu --with-optimisation=-O2 --with-cache=internal --with-device-uid=0 --with-device-gid=6 --with-device-mode=0660 --with-default-pid-dir=/run --with-default-run-dir=/run/lvm --with-default-locking-dir=/run/lock/lvm --with-thin=internal --with-thin-check=/usr/sbin/thin_check --with-thin-dump=/usr/sbin/thin_dump --with-thin-repair=/usr/sbin/thin_repair --enable-applib --enable-blkid_wiping --enable-cmdlib --enable-dmeventd --enable-editline --enable-lvmlockd-dlm --enable-lvmlockd-sanlock --enable-lvmpolld --enable-notify-dbus --enable-pkgconfig --enable-udev_rules --enable-udev_sync --enable-write_install --disable-readline
root@myvis0612:/var/tmp/unit14-lab# lvm help lvcreate 2>&1 | grep -i vdo || true
        [    --pooldatavdo y|n ]
        [    --vdosettings String ]
  Create a LV that returns VDO when used.
  lvcreate --type vdo -L|--size Size[m|UNIT] VG
        [    --vdo ]
        [    --vdopool LV_new ]
        [    --vdosettings String ]
root@myvis0612:/var/tmp/unit14-lab# command -v vdostats || true
root@myvis0612:/var/tmp/unit14-lab# lsmod | grep -i kvdo

# ==================== 96. 在 loop16 上创建 XFS 并启用配额 ====================
# 核对 quota.img 对应的设备及容量。卸载后重新格式化，以用户和组配额选项挂载，再检查配额记账与强制执行状态。
root@myvis0612:~# losetup -l /dev/loop16
NAME        SIZELIMIT OFFSET AUTOCLEAR RO BACK-FILE                             DIO LOG-SEC
/dev/loop16         0      0         0  0 /var/tmp/unit14-lab/devices/quota.img   0     512
root@myvis0612:~# losetup -j /var/tmp/unit14-lab/devices/quota.img
/dev/loop16: [2050]:1057378 (/var/tmp/unit14-lab/devices/quota.img)
root@myvis0612:~# blockdev --getsize64 /dev/loop16
1073741824
root@myvis0612:~# findmnt -S /dev/loop16
TARGET                SOURCE      FSTYPE OPTIONS
/mnt/unit14-lab/quota /dev/loop16 xfs    rw,relatime,inode64,logbufs=8,logbsize=32k,usrquota,grpquota
root@myvis0612:~# umount /mnt/unit14-lab/quota
root@myvis0612:~# findmnt -S /dev/loop16
root@myvis0612:~# command -v mkfs.xfs
/usr/sbin/mkfs.xfs
root@myvis0612:~# command -v xfs_quota
/usr/sbin/xfs_quota
root@myvis0612:~# command -v runuser
/usr/sbin/runuser
root@myvis0612:~# command -v runuser
/usr/sbin/runuser
root@myvis0612:~# mkfs.xfs -f /dev/loop16
meta-data=/dev/loop16            isize=512    agcount=4, agsize=65536 blks
         =                       sectsz=512   attr=2, projid32bit=1
         =                       crc=1        finobt=1, sparse=1, rmapbt=1
         =                       reflink=1    bigtime=1 inobtcount=1 nrext64=1
         =                       exchange=0   metadir=0
data     =                       bsize=4096   blocks=262144, imaxpct=25
         =                       sunit=0      swidth=0 blks
naming   =version 2              bsize=4096   ascii-ci=0, ftype=1, parent=0
log      =internal log           bsize=4096   blocks=16384, version=2
         =                       sectsz=512   sunit=0 blks, lazy-count=1
realtime =none                   extsz=4096   blocks=0, rtextents=0
         =                       rgcount=0    rgsize=0 extents
         =                       zoned=0      start=0 reserved=0
Discarding blocks...Done.
root@myvis0612:~# lsblk -f /dev/loop16
NAME   FSTYPE FSVER LABEL UUID                                 FSAVAIL FSUSE% MOUNTPOINTS
loop16 xfs                16037a54-b08d-4b72-8e9d-807f7150bd7e
root@myvis0612:~# blkid /dev/loop16
/dev/loop16: UUID="16037a54-b08d-4b72-8e9d-807f7150bd7e" BLOCK_SIZE="512" TYPE="xfs"
root@myvis0612:~# mkdir -p /mnt/unit14-lab/quota
root@myvis0612:~# mount -t xfs -o uquota,gquota /dev/loop16 /mnt/unit14-lab/quota
root@myvis0612:~# df -hT /mnt/unit14-lab/quota
Filesystem     Type  Size  Used Avail Use% Mounted on
/dev/loop16    xfs   960M   51M  910M   6% /mnt/unit14-lab/quota
root@myvis0612:~# findmnt -no SOURCE,FSTYPE,OPTIONS /mnt/unit14-lab/quota
/dev/loop16 xfs rw,relatime,inode64,logbufs=8,logbsize=32k,usrquota,grpquota
root@myvis0612:~# xfs_quota -x -c 'state' /mnt/unit14-lab/quota
User quota state on /mnt/unit14-lab/quota (/dev/loop16)
  Accounting: ON
  Enforcement: ON
  Inode: #131 (1 blocks, 1 extents)
Blocks grace time: [7 days]
Blocks max warnings: 0
Inodes grace time: [7 days]
Inodes max warnings: 0
Realtime Blocks grace time: [7 days]
Realtime Blocks max warnings: 0
Group quota state on /mnt/unit14-lab/quota (/dev/loop16)
  Accounting: ON
  Enforcement: ON
  Inode: #132 (1 blocks, 1 extents)
Blocks grace time: [7 days]
Blocks max warnings: 0
Inodes grace time: [7 days]
Inodes max warnings: 0
Realtime Blocks grace time: [7 days]
Realtime Blocks max warnings: 0
Project quota state on /mnt/unit14-lab/quota (/dev/loop16)
  Accounting: OFF
  Enforcement: OFF
  Inode: N/A
Blocks grace time: [--------]
Blocks max warnings: 0
Inodes grace time: [--------]
Inodes max warnings: 0
Realtime Blocks grace time: [--------]
Realtime Blocks max warnings: 0

# ==================== 97. 准备配额账户和目录并设置限额 ====================
# 三个账户同属 xq_lab。记录中三个目录的所有者均设为 xq_user01，组成员通过 2770 权限写入。用户软、硬限额为 120M、150M，组限额为 220M、260M。
root@myvis0612:~# groupadd -f xq_lab
root@myvis0612:~# getent group xq_lab
xq_lab:x:1063:
root@myvis0612:~# useradd -M -s /usr/sbin/nologin -g xq_lab xq_user01
useradd: user 'xq_user01' already exists
root@myvis0612:~# id xq_user01
uid=1055(xq_user01) gid=1063(xq_lab) groups=1063(xq_lab)
root@myvis0612:~# id xq_user02
uid=1056(xq_user02) gid=1063(xq_lab) groups=1063(xq_lab)
root@myvis0612:~# id xq_user03
uid=1057(xq_user03) gid=1063(xq_lab) groups=1063(xq_lab)
root@myvis0612:~# mkdir -p /mnt/unit14-lab/quota/user01
root@myvis0612:~# mkdir -p /mnt/unit14-lab/quota/user02
root@myvis0612:~# mkdir -p /mnt/unit14-lab/quota/user03
root@myvis0612:~# chown xq_user01:xq_lab /mnt/unit14-lab/quota/user01
root@myvis0612:~# chown xq_user01:xq_lab /mnt/unit14-lab/quota/user02
root@myvis0612:~# chown xq_user01:xq_lab /mnt/unit14-lab/quota/user03
root@myvis0612:~# chmod 2770 /mnt/unit14-lab/quota/user01
root@myvis0612:~# chmod 2770 /mnt/unit14-lab/quota/user02
root@myvis0612:~# chmod 2770 /mnt/unit14-lab/quota/user03
root@myvis0612:~# xfs_quota -x -c 'limit -u bsoft=120m bhard=150m xq_user01' /mnt/unit14-lab/quota
root@myvis0612:~# xfs_quota -x -c 'limit -u bsoft=120m bhard=150m xq_user02' /mnt/unit14-lab/quota
root@myvis0612:~# xfs_quota -x -c 'limit -u bsoft=120m bhard=150m xq_user03' /mnt/unit14-lab/quota
root@myvis0612:~# xfs_quota -x -c 'report -u -h' /mnt/unit14-lab/quota
User quota on /mnt/unit14-lab/quota (/dev/loop16)
                        Blocks
User ID      Used   Soft   Hard Warn/Grace
---------- ---------------------------------
root            0      0      0  00 [------]
xq_user01       0   120M   150M  00 [------]
xq_user02       0   120M   150M  00 [------]
xq_user03       0   120M   150M  00 [------]

root@myvis0612:~# xfs_quota -x -c 'limit -g bsoft=220m bhard=260m xq_lab' /mnt/unit14-lab/quota
root@myvis0612:~# xfs_quota -x -c 'report -g -h' /mnt/unit14-lab/quota
Group quota on /mnt/unit14-lab/quota (/dev/loop16)
                        Blocks
Group ID     Used   Soft   Hard Warn/Grace
---------- ---------------------------------
root            0      0      0  00 [------]
xq_lab          0   220M   260M  00 [------]


# ==================== 98. 验证用户软限额和硬限额 ====================
# 先写入 130 MiB，超过软限额后仍可写入。再追加 25 MiB 时触及硬限额，文件停在 150 MiB。删除测试文件后再次查询。
root@myvis0612:~# runuser -u xq_user01 -- dd if=/dev/zero of=/mnt/unit14-lab/quota/user01/test.img bs=1M count=130 status=progress
130+0 records in
130+0 records out
136314880 bytes (136 MB, 130 MiB) copied, 0.186085 s, 733 MB/s
root@myvis0612:~# ls -lh /mnt/unit14-lab/quota/user01/test.img
-rw-r--r-- 1 xq_user01 xq_lab 130M Dec  8 08:27 /mnt/unit14-lab/quota/user01/test.img
root@myvis0612:~# xfs_quota -x -c 'quota -h -u xq_user01' /mnt/unit14-lab/quota
Disk quotas for User xq_user01 (1055)
Filesystem   Blocks  Quota  Limit Warn/Time    Mounted on
/dev/loop16    130M   120M   150M  00 [6 days] /mnt/unit14-lab/quota
root@myvis0612:~# runuser -u xq_user01 -- sh -c 'dd if=/dev/zero bs=1M count=25 status=progress >> /mnt/unit14-lab/quota/user01/test.img'
dd: IO error: Disk quota exceeded
root@myvis0612:~# ls -lh /mnt/unit14-lab/quota/user01/test.img
-rw-r--r-- 1 xq_user01 xq_lab 150M Dec  8 08:31 /mnt/unit14-lab/quota/user01/test.img
root@myvis0612:~# xfs_quota -x -c 'quota -h -u xq_user01' /mnt/unit14-lab/quota
Disk quotas for User xq_user01 (1055)
Filesystem   Blocks  Quota  Limit Warn/Time    Mounted on
/dev/loop16    150M   120M   150M  00 [6 days] /mnt/unit14-lab/quota
root@myvis0612:~# rm -f /mnt/unit14-lab/quota/user01/test.img
root@myvis0612:~# xfs_quota -x -c 'quota -h -u xq_user01' /mnt/unit14-lab/quota

# ==================== 99. 验证共享组配额并核对最终占用 ====================
# 三名用户各尝试写入 90 MiB，实际分别写入 90、90、80 MiB。第三次写入触及组硬限额，组用量达到 260 MiB，此时文件系统仍有 650M 可用。
root@myvis0612:~# runuser -u xq_user01 -- dd if=/dev/zero of=/mnt/unit14-lab/quota/user01/group-test.img bs=1M count=90 status=progress
90+0 records in
90+0 records out
94371840 bytes (94 MB, 90 MiB) copied, 0.125569 s, 755 MB/s
root@myvis0612:~# runuser -u xq_user02 -- dd if=/dev/zero of=/mnt/unit14-lab/quota/user02/group-test.img bs=1M count=90 status=progress
90+0 records in
90+0 records out
94371840 bytes (94 MB, 90 MiB) copied, 0.161965 s, 586 MB/s
root@myvis0612:~# runuser -u xq_user03 -- dd if=/dev/zero of=/mnt/unit14-lab/quota/user03/group-test.img bs=1M count=90 status=progress
dd: IO error: Disk quota exceeded
root@myvis0612:~# xfs_quota -x -c 'quota -h -g xq_lab' /mnt/unit14-lab/quota
Disk quotas for Group xq_lab (1063)
Filesystem   Blocks  Quota  Limit Warn/Time    Mounted on
/dev/loop16    260M   220M   260M  00 [7 days] /mnt/unit14-lab/quota
root@myvis0612:~# xfs_quota -x -c 'report -g -h' /mnt/unit14-lab/quota
Group quota on /mnt/unit14-lab/quota (/dev/loop16)
                        Blocks
Group ID     Used   Soft   Hard Warn/Grace
---------- ---------------------------------
root            0      0      0  00 [------]
xq_lab       260M   220M   260M  00 [7 days]

root@myvis0612:~# ls -lh /mnt/unit14-lab/quota/user01/
total 90M
-rw-r--r-- 1 xq_user01 xq_lab 90M Dec  8 08:41 group-test.img
root@myvis0612:~# ls -lh /mnt/unit14-lab/quota/user02/
total 90M
-rw-r--r-- 1 xq_user02 xq_lab 90M Dec  8 08:41 group-test.img
root@myvis0612:~# ls -lh /mnt/unit14-lab/quota/user03/
total 80M
-rw-r--r-- 1 xq_user03 xq_lab 80M Dec  8 08:42 group-test.img
root@myvis0612:~# xfs_quota -x -c 'report -u -h' /mnt/unit14-lab/quota
User quota on /mnt/unit14-lab/quota (/dev/loop16)
                        Blocks
User ID      Used   Soft   Hard Warn/Grace
---------- ---------------------------------
root            0      0      0  00 [------]
xq_user01     90M   120M   150M  00 [------]
xq_user02     90M   120M   150M  00 [------]
xq_user03     80M   120M   150M  00 [------]

root@myvis0612:~# xfs_quota -x -c 'report -g -h' /mnt/unit14-lab/quota
Group quota on /mnt/unit14-lab/quota (/dev/loop16)
                        Blocks
Group ID     Used   Soft   Hard Warn/Grace
---------- ---------------------------------
root            0      0      0  00 [------]
xq_lab       260M   220M   260M  00 [6 days]

root@myvis0612:~# df -hT /mnt/unit14-lab/quota
Filesystem     Type  Size  Used Avail Use% Mounted on
/dev/loop16    xfs   960M  311M  650M  33% /mnt/unit14-lab/quota
root@myvis0612:~# find /mnt/unit14-lab/quota -type f -ls
      134  92160 -rw-r--r--   1 xq_user01 xq_lab   94371840 Dec  8 08:41 /mnt/unit14-lab/quota/user01/group-test.img
   524417  92160 -rw-r--r--   1 xq_user02 xq_lab   94371840 Dec  8 08:41 /mnt/unit14-lab/quota/user02/group-test.img
  1179777  81920 -rw-r--r--   1 xq_user03 xq_lab   83886080 Dec  8 08:42 /mnt/unit14-lab/quota/user03/group-test.img

```
