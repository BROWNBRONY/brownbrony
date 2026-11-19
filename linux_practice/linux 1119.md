```bash
# ==================== 58. 创建救援实验镜像并挂载 Loop 文件系统 ====================
# 进入期中救援实验目录，创建镜像和挂载点目录。
brown@myvis0612:~$ cd ~/linux-lab/midterm/01-rescue
brown@myvis0612:~/linux-lab/midterm/01-rescue$ mkdir -p image mountpoint

# truncate 创建逻辑大小为 256 MiB 的稀疏镜像；du 显示其实际占用空间较小。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ truncate -s 256M image/rescue-fstab.img
brown@myvis0612:~/linux-lab/midterm/01-rescue$ ls -lh image/rescue-fstab.img
-rw-rw-r-- 1 brown brown 256M Nov  7 01:38 image/rescue-fstab.img
brown@myvis0612:~/linux-lab/midterm/01-rescue$ du -h image/rescue-fstab.img
17M     image/rescue-fstab.img

# 将镜像关联到空闲 Loop 设备，并把设备路径保存到变量。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ LOOPDEV=$(sudo losetup --find --show image/rescue-fstab.img)
brown@myvis0612:~/linux-lab/midterm/01-rescue$ echo "$LOOPDEV"
/dev/loop5

# 在 Loop 设备上创建 ext4 文件系统，并取得其 UUID。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo mkfs.ext4 -F "$LOOPDEV"
mke2fs 1.47.2 (1-Jan-2025)
Creating filesystem with 65536 4k blocks and 65536 inodes
Filesystem UUID: a2e32b4e-46a8-4a34-ab6a-97524cbee568
Writing superblocks and filesystem accounting information: done
brown@myvis0612:~/linux-lab/midterm/01-rescue$ FS_UUID=$(sudo blkid -s UUID -o value "$LOOPDEV")
brown@myvis0612:~/linux-lab/midterm/01-rescue$ echo "$FS_UUID"
a2e32b4e-46a8-4a34-ab6a-97524cbee568

# 挂载文件系统并写入测试文件。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo mount "$LOOPDEV" mountpoint
brown@myvis0612:~/linux-lab/midterm/01-rescue$ findmnt mountpoint
TARGET                                             SOURCE     FSTYPE OPTIONS
/home/brown/linux-lab/midterm/01-rescue/mountpoint /dev/loop5 ext4   rw,relatime
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo sh -c 'echo "fstab rescue practice" > mountpoint/rescue-test.txt'
brown@myvis0612:~/linux-lab/midterm/01-rescue$ cat mountpoint/rescue-test.txt
fstab rescue practice

# ==================== 59. 使用独立 fstab 测试挂载故障与恢复 ====================
# 生成只用于实验的 fstab.test，避免直接破坏系统的 /etc/fstab。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ printf 'UUID=%s %s ext4 defaults,nofail 0 2\n' \
> "$FS_UUID" \
> "$PWD/mountpoint" \
> > fstab.test
brown@myvis0612:~/linux-lab/midterm/01-rescue$ cat fstab.test
UUID=a2e32b4e-46a8-4a34-ab6a-97524cbee568 /home/brown/linux-lab/midterm/01-rescue/mountpoint ext4 defaults,nofail 0 2

# -T 指定替代的 fstab 文件；正确配置可以重新挂载并读回原数据。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo umount mountpoint
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo mount -a -T "$PWD/fstab.test"
brown@myvis0612:~/linux-lab/midterm/01-rescue$ cat mountpoint/rescue-test.txt
fstab rescue practice

# 保存正确副本，然后故意生成错误配置。
# 这里的 sed 会把从 UUID= 开始的整行全部替换，既产生错误 UUID，也破坏了字段结构。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ cp fstab.test fstab.test.good
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sed 's/UUID=.*/UUID=11111111-2222-3333-4444-555555555555/' \
> fstab.test.good > fstab.test.bad
brown@myvis0612:~/linux-lab/midterm/01-rescue$ cat fstab.test.bad
UUID=11111111-2222-3333-4444-555555555555

# 错误文件因字段不完整产生解析错误；恢复正确副本后挂载成功。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo umount mountpoint
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo mount -a -T "$PWD/fstab.test.bad"
mount: /home/brown/linux-lab/midterm/01-rescue/fstab.test.bad: parse error at line 1 -- ignored
brown@myvis0612:~/linux-lab/midterm/01-rescue$ cp fstab.test.good fstab.test
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo mount -a -T "$PWD/fstab.test"
brown@myvis0612:~/linux-lab/midterm/01-rescue$ findmnt mountpoint
TARGET                                             SOURCE     FSTYPE OPTIONS
/home/brown/linux-lab/midterm/01-rescue/mountpoint /dev/loop5 ext4   rw,relatime

# ==================== 60. 创建用户并修复登录 Shell ====================
# 创建使用 Bash 的救援用户并设置密码。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo useradd -m -s /bin/bash rescueuser2
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo passwd rescueuser2
New password:
Retype new password:
passwd: password updated successfully
brown@myvis0612:~/linux-lab/midterm/01-rescue$ getent passwd rescueuser2
rescueuser2:x:1004:1006::/home/rescueuser2:/bin/bash

# 故意将登录 Shell 改成无效路径，再恢复为 /bin/bash。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo usermod -s /bin/invalid-shell rescueuser2
usermod: Warning: missing or non-executable shell '/bin/invalid-shell'
brown@myvis0612:~/linux-lab/midterm/01-rescue$ getent passwd rescueuser2
rescueuser2:x:1004:1006::/home/rescueuser2:/bin/invalid-shell
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo usermod -s /bin/bash rescueuser2

# 使用登录环境切换到新用户，验证用户名、主目录和 Shell。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ sudo -iu rescueuser2
rescueuser2@myvis0612:~$ whoami
rescueuser2
rescueuser2@myvis0612:~$ echo "$SHELL"
/bin/bash
rescueuser2@myvis0612:~$ exit
logout

# ==================== 61. 查看系统启动状态与错误日志 ====================
# 查看启动耗时和默认 systemd target。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ systemd-analyze time
Startup finished in 1.958s (kernel) + 6.797s (initrd) + 1min 32.980s (userspace) = 1min 41.736s
graphical.target reached after 49.190s in userspace.
brown@myvis0612:~/linux-lab/midterm/01-rescue$ systemctl get-default
graphical.target

# 查看当前启动中失败的服务。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ systemctl list-units --type=service --state=failed
  UNIT LOAD ACTIVE SUB DESCRIPTION

0 loaded units listed.

# journalctl -b 查看当前启动，-b -1 查看上一次启动，-p err 只保留错误级别消息。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ journalctl -b -p err
...
systemd[1]: Timed out waiting for device dev-disk-by\x2duuid-7eaa9ec9\x2dc5d0\x2d4734\x2db553...
brown@myvis0612:~/linux-lab/midterm/01-rescue$ journalctl -b -1 -p err
...
systemd[1]: Failed to start fwupd-refresh.service - Refresh fwupd metadata and update motd.

# ==================== 62. 练习 test、命令分组和文本字段提取 ====================
# test 通过退出状态判断文件类型、目录、数字关系和字符串条件。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ test -f /etc/passwd
brown@myvis0612:~/linux-lab/midterm/01-rescue$ echo "$?"
0
brown@myvis0612:~/linux-lab/midterm/01-rescue$ test -L /bin
brown@myvis0612:~/linux-lab/midterm/01-rescue$ echo "$?"
0
brown@myvis0612:~/linux-lab/midterm/01-rescue$ test -d /etc
brown@myvis0612:~/linux-lab/midterm/01-rescue$ echo "$?"
0
brown@myvis0612:~/linux-lab/midterm/01-rescue$ test 10 -gt 5
brown@myvis0612:~/linux-lab/midterm/01-rescue$ echo "$?"
0
brown@myvis0612:~/linux-lab/midterm/01-rescue$ test 10 -eq 9
brown@myvis0612:~/linux-lab/midterm/01-rescue$ echo "$?"
1

# 圆括号在子 Shell 中执行；花括号在当前 Shell 中执行，末尾需要分号。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ (date; uptime; uname -r)
Sat Nov  7 07:31:29 AM UTC 2026
 07:31:29 up 2 days, 21:55,  1 user,  load average: 0.09, 0.04, 0.01
7.0.0-42-generic
brown@myvis0612:~/linux-lab/midterm/01-rescue$ { date; uptime; uname -r; }
Sat Nov  7 07:31:49 AM UTC 2026
 07:31:49 up 2 days, 21:56,  1 user,  load average: 0.06, 0.03, 0.01
7.0.0-42-generic

# grep 查找记录，cut 使用冒号分隔 /etc/passwd 并提取用户名与登录 Shell。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ grep -n '^root:' /etc/passwd
1:root:x:0:0:root:/root:/bin/bash
brown@myvis0612:~/linux-lab/midterm/01-rescue$ cut -d ':' -f 1,7 /etc/passwd
root:/bin/bash
daemon:/usr/sbin/nologin
...
brown:/bin/bash
rescueuser:/bin/bash
rescueuser2:/bin/bash

# tee 将标准输入同时显示在终端并写入文件。
brown@myvis0612:~/linux-lab/midterm/01-rescue$ echo "今天是个好日子" | tee memo.txt
今天是个好日子

# ==================== 63. 初始化 Unit 08 并复习 Bash 状态信息 ====================
# 建立报告、数据和脚本目录。
brown@myvis0612:~/linux-lab$ mkdir -p unit08-bash
brown@myvis0612:~/linux-lab$ cd unit08-bash
brown@myvis0612:~/linux-lab/unit08-bash$ mkdir -p reports data scripts
brown@myvis0612:~/linux-lab/unit08-bash$ ls -ld reports data scripts
drwxrwxr-x 2 brown brown 4096 Nov 12 09:41 data
drwxrwxr-x 2 brown brown 4096 Nov 12 09:41 reports
drwxrwxr-x 2 brown brown 4096 Nov 12 09:41 scripts

# 查看 Bash 路径、版本、默认登录 Shell 和当前 Shell PID。
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$BASH"
/bin/bash
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$BASH_VERSION"
5.3.9(1)-release
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$SHELL"
/bin/bash
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$$"
1246

# 对比成功、命令不存在和路径不存在时的退出状态。
brown@myvis0612:~/linux-lab/unit08-bash$ ls reports
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$?"
0
brown@myvis0612:~/linux-lab/unit08-bash$ unit08_command_does_not_exist
unit08_command_does_not_exist: command not found
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$?"
127
brown@myvis0612:~/linux-lab/unit08-bash$ ls /unit08_path_that_does_not_exist
ls: cannot access '/unit08_path_that_does_not_exist': No such file or directory
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$?"
2

# 算术展开和命令替换。
brown@myvis0612:~/linux-lab/unit08-bash$ SECONDS_PER_YEAR=$((60 * 60 * 24 * 365))
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$SECONDS_PER_YEAR"
31536000
brown@myvis0612:~/linux-lab/unit08-bash$ HOST=$(hostname)
brown@myvis0612:~/linux-lab/unit08-bash$ KERNEL=$(uname -r)
brown@myvis0612:~/linux-lab/unit08-bash$ echo "My hostname is '$HOST' and kernel version is '$KERNEL'"
My hostname is 'myvis0612' and kernel version is '7.0.0-42-generic'

# ==================== 64. 使用命令连接符控制执行流程 ====================
# 分号无条件执行下一条命令；&& 只在前一条成功时继续；|| 只在前一条失败时继续。
brown@myvis0612:~/linux-lab/unit08-bash$ false; echo "Second command executed"
Second command executed
brown@myvis0612:~/linux-lab/unit08-bash$ false && echo "This will not execute"
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$?"
1
brown@myvis0612:~/linux-lab/unit08-bash$ false || echo "Previous command failed"
Previous command failed

# && 与 || 优先级相同并从左向右结合，因此下面两个 echo 都会执行。
brown@myvis0612:~/linux-lab/unit08-bash$ false || echo "A" && echo "B"
A
B
brown@myvis0612:~/linux-lab/unit08-bash$ false || (echo "A" && echo "B")
A
B

# ==================== 65. 编写状态检查和文件判断脚本 ====================
# check-status.sh 组合 hostname、uname、test、&& 和 || 完成系统检查。
brown@myvis0612:~/linux-lab/unit08-bash$ chmod u+x scripts/check-status.sh
brown@myvis0612:~/linux-lab/unit08-bash$ ./scripts/check-status.sh
Starting system check...
myvis0612
Hostname check: OK
7.0.0-42-generic
Kernel check: OK
Lab directory: OK
System check finished.
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$?"
0

# checkfile.sh 使用第一个位置参数 $1 判断指定路径是否存在。
brown@myvis0612:~/linux-lab/unit08-bash$ ./scripts/checkfile.sh /etc/passwd
/etc/passwd exists
brown@myvis0612:~/linux-lab/unit08-bash$ ./scripts/checkfile.sh /unit08_not_exist
/unit08_not_exist does not exist

# 练习文件时间、字符串、数值和组合条件。
brown@myvis0612:~/linux-lab/unit08-bash$ test /etc/passwd -nt /etc/group
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$?"
0
brown@myvis0612:~/linux-lab/unit08-bash$ test /etc/passwd -ot /etc/group
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$?"
1
brown@myvis0612:~/linux-lab/unit08-bash$ NAME="brown"
brown@myvis0612:~/linux-lab/unit08-bash$ test -n "$NAME"
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$?"
0
brown@myvis0612:~/linux-lab/unit08-bash$ test -z "$NAME"
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$?"
1
brown@myvis0612:~/linux-lab/unit08-bash$ [[ -f /etc/passwd && -r /etc/passwd ]]
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$?"
0

# myfileperm.sh 按路径类型输出不同结果。
brown@myvis0612:~/linux-lab/unit08-bash$ ./scripts/myfileperm.sh /etc/passwd
/etc/passwd is a regular file
brown@myvis0612:~/linux-lab/unit08-bash$ ./scripts/myfileperm.sh /etc
/etc is a directory
brown@myvis0612:~/linux-lab/unit08-bash$ ./scripts/myfileperm.sh /unit08_not_exist
/unit08_not_exist is non exist

# ==================== 66. 练习别名、标准输出和标准错误 ====================
# 查看已有别名，并建立向标准错误输出的 myerr。
brown@myvis0612:~/linux-lab/unit08-bash$ alias ls
alias ls='ls --color=auto'
brown@myvis0612:~/linux-lab/unit08-bash$ alias ll
alias ll='ls -alF'
brown@myvis0612:~/linux-lab/unit08-bash$ alias myerr='echo "I am error message" >&2'
brown@myvis0612:~/linux-lab/unit08-bash$ myerr
I am error message

# 2>/dev/null 丢弃标准错误；用 > 只重定向标准输出，因此不会捕获错误消息。
brown@myvis0612:~/linux-lab/unit08-bash$ myerr 2>/dev/null
brown@myvis0612:~/linux-lab/unit08-bash$ myerr > reports/alias-test.txt
I am error message
brown@myvis0612:~/linux-lab/unit08-bash$ cat reports/alias-test.txt

# 2> 可以把标准错误写入文件。
brown@myvis0612:~/linux-lab/unit08-bash$ myerr 2> reports/alias-error.txt
brown@myvis0612:~/linux-lab/unit08-bash$ cat reports/alias-error.txt
I am error message

# 反斜杠可绕过同名别名，直接执行外部 mv 命令。
brown@myvis0612:~/linux-lab/unit08-bash$ printf 'original data\n' > data/source.txt
brown@myvis0612:~/linux-lab/unit08-bash$ mkdir -p data/destination
brown@myvis0612:~/linux-lab/unit08-bash$ \mv data/source.txt data/destination/

# ==================== 67. 使用重定向、子 Shell 和 Here Document ====================
# > 覆盖文件，>> 追加文件；也可以把一组命令的输出整体重定向。
brown@myvis0612:~/linux-lab/unit08-bash$ date > reports/system-report.txt
brown@myvis0612:~/linux-lab/unit08-bash$ uptime >> reports/system-report.txt
brown@myvis0612:~/linux-lab/unit08-bash$ uname -r >> reports/system-report.txt
brown@myvis0612:~/linux-lab/unit08-bash$ cat reports/system-report.txt
Mon Nov 16 09:04:22 AM UTC 2026
 09:04:22 up 11 days, 23:28, 1 user, load average: 0.00, 0.00, 0.00
7.0.0-42-generic
brown@myvis0612:~/linux-lab/unit08-bash$ (date; uptime; uname -r) > reports/system-report.txt

# 子 Shell 内修改变量不会影响父 Shell。
brown@myvis0612:~/linux-lab/unit08-bash$ TEST_VAR="parent"
brown@myvis0612:~/linux-lab/unit08-bash$ (TEST_VAR="child"; echo "$TEST_VAR")
child
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$TEST_VAR"
parent

# 分别保存标准输出、标准错误，或用 2>&1 合并两者。
brown@myvis0612:~/linux-lab/unit08-bash$ find /etc -name '*passwd*' > reports/passwd-files.txt
find: ‘/etc/ssl/private’: Permission denied
...
brown@myvis0612:~/linux-lab/unit08-bash$ find /etc -name '*passwd*' 2> reports/find-errors.txt
/etc/pam.d/passwd
/etc/pam.d/chpasswd
/etc/passwd
/etc/passwd-
/etc/security/opasswd
brown@myvis0612:~/linux-lab/unit08-bash$ find /etc -name '*passwd*' > reports/find-all.txt 2>&1

# 重定向按从左到右执行；顺序不同会导致错误输出去向不同。
brown@myvis0612:~/linux-lab/unit08-bash$ find /etc -name '*passwd*' > reports/order-a.txt 2>&1
brown@myvis0612:~/linux-lab/unit08-bash$ find /etc -name '*passwd*' 2>&1 > reports/order-b.txt
find: ‘/etc/ssl/private’: Permission denied
find: ‘/etc/credstore.encrypted’: Permission denied
...

# 带单引号的 EOF 不展开变量；不加引号时会展开变量和命令替换。
brown@myvis0612:~/linux-lab/unit08-bash$ cat > reports/here-document.txt <<'EOF'
> Bash standard input test
> This is the second line.
> This is the third line.
> EOF
brown@myvis0612:~/linux-lab/unit08-bash$ cat <<EOF
> Hostname: $HOSTNAME
> Kernel: $(uname -r)
> EOF
Hostname: myvis0612
Kernel: 7.0.0-42-generic

# ==================== 68. 使用管道分析账户、服务和网络信息 ====================
# 查找配置文件并统计数量；权限错误走标准错误，不会进入 wc 管道。
brown@myvis0612:~/linux-lab/unit08-bash$ find /etc -type f -name '*.conf' | wc -l
find: ‘/etc/ssl/private’: Permission denied
...
98
brown@myvis0612:~/linux-lab/unit08-bash$ find /etc -name '*passwd*' 2>/dev/null | wc -l
5

# 提取账户和登录 Shell，并统计各 Shell 的使用数量。
brown@myvis0612:~/linux-lab/unit08-bash$ cut -d: -f1,7 /etc/passwd > reports/account-shells.txt
brown@myvis0612:~/linux-lab/unit08-bash$ cut -d: -f7 /etc/passwd | sort | uniq -c
      4 /bin/bash
      2 /bin/false
      2 /bin/sh
      1 /bin/sync
     29 /usr/sbin/nologin
brown@myvis0612:~/linux-lab/unit08-bash$ cut -d: -f7 /etc/passwd | sort | uniq -c > reports/shell-count.txt

# 从 ip 输出中提取 IPv4 地址，并用 tee 同时显示和保存结果。
brown@myvis0612:~/linux-lab/unit08-bash$ ip -4 -o addr show | awk '{print $4}' | cut -d/ -f1
127.0.0.1
10.0.2.15
brown@myvis0612:~/linux-lab/unit08-bash$ ip -4 -o addr show | awk '{print $4}' | cut -d/ -f1 | tee reports/live-analysis.txt
127.0.0.1
10.0.2.15
brown@myvis0612:~/linux-lab/unit08-bash$ date | tee -a reports/live-analysis.txt
Mon Nov 16 09:56:56 AM UTC 2026

# ==================== 69. 生成系统程序校验值清单 ====================
# 以 NUL 字符分隔文件名，安全处理带空格的路径，为 /usr/bin 和 /usr/sbin 生成 MD5 清单。
brown@myvis0612:~/linux-lab/unit08-bash$ find /usr/bin /usr/sbin -type f -print0 | sort -z | xargs -0 -r md5sum > reports/binary-checksums.md5
brown@myvis0612:~/linux-lab/unit08-bash$ wc -l reports/binary-checksums.md5
1313 reports/binary-checksums.md5

# 单独计算 passwd 的校验值，并在清单中验证结果一致。
brown@myvis0612:~/linux-lab/unit08-bash$ md5sum /usr/bin/passwd
8dcbb789d228f12313581854b3225167  /usr/bin/passwd
brown@myvis0612:~/linux-lab/unit08-bash$ grep '/usr/bin/passwd' reports/binary-checksums.md5
8dcbb789d228f12313581854b3225167  /usr/bin/passwd

# ==================== 70. 分割、合并并校验大文件 ====================
# 从随机设备生成 200 MiB 测试文件。
brown@myvis0612:~/linux-lab/unit08-bash$ dd if=/dev/urandom of=data/bigfile bs=1M count=200 status=progress
200+0 records in
200+0 records out
209715200 bytes (210 MB, 200 MiB) copied, 1.21825 s, 172 MB/s
brown@myvis0612:~/linux-lab/unit08-bash$ stat -c '%s bytes' data/bigfile
209715200 bytes

# 每 20 MiB 分割一次，共产生 10 个分片。
brown@myvis0612:~/linux-lab/unit08-bash$ split -b 20M data/bigfile data/sfile
brown@myvis0612:~/linux-lab/unit08-bash$ ls data/sfile* | wc -l
10

# 按名称顺序连接分片；cmp 状态 0 和相同 SHA-256 均证明重组结果一致。
brown@myvis0612:~/linux-lab/unit08-bash$ cat data/sfile* > data/bigfile2
brown@myvis0612:~/linux-lab/unit08-bash$ cmp data/bigfile data/bigfile2
brown@myvis0612:~/linux-lab/unit08-bash$ echo "$?"
0
brown@myvis0612:~/linux-lab/unit08-bash$ sha256sum data/bigfile data/bigfile2
33c6ccb4f17d115ee2e4a563b0b7fdd5eb26b8ad72d4d27b4623df3357e667f2  data/bigfile
33c6ccb4f17d115ee2e4a563b0b7fdd5eb26b8ad72d4d27b4623df3357e667f2  data/bigfile2

# ==================== 71. 生成并验证 Unit 08 综合系统报告 ====================
# 综合脚本收集主机名、内核、用户、运行时间、IPv4、配置文件数量、账户 Shell 和大日志文件。
brown@myvis0612:~/linux-lab/unit08-bash$ chmod u+x scripts/unit08-final.sh
brown@myvis0612:~/linux-lab/unit08-bash$ ./scripts/unit08-final.sh
Report generated: /home/brown/linux-lab/unit08-bash/reports/final-report.txt
brown@myvis0612:~/linux-lab/unit08-bash$ cat reports/final-report.txt
========== UNIT08 SYSTEM REPORT ==========

[HOSTNAME]
myvis0612

[KERNEL]
7.0.0-42-generic

[CURRENT USER]
brown

[UPTIME]
 09:06:50 up 14 days, 23:31,  1 user,  load average: 0.09, 0.03, 0.01

[IPV4 ADDRESSES]
lo 127.0.0.1/8
enp0s3 10.0.2.15/24

[CONFIG FILE COUNT]
98

[ACCOUNT SHELL STATISTICS]
      4 /bin/bash
      2 /bin/false
      2 /bin/sh
      1 /bin/sync
     29 /usr/sbin/nologin

[TOP 10 LARGE FILES IN /var/log]
25165824 /var/log/journal/7dde681f9fcc42e88824cd36dd184ae0/system@c15f0133cd5d4ca8904fad9509ae6187-00000000000017fd-00065d25ecd09b07.journal
16777216 /var/log/journal/7dde681f9fcc42e88824cd36dd184ae0/system.journal
8388608 /var/log/journal/7dde681f9fcc42e88824cd36dd184ae0/user-1000.journal
...

========== REPORT FINISHED ==========

# 验证报告行数、关键章节、非空状态和 SHA-256 校验值。
brown@myvis0612:~/linux-lab/unit08-bash$ wc -l reports/final-report.txt
41 reports/final-report.txt
brown@myvis0612:~/linux-lab/unit08-bash$ grep -n 'HOSTNAME\|KERNEL\|IPV4 ADDRESSES\|CONFIG FILE COUNT' reports/final-report.txt
3:[HOSTNAME]
6:[KERNEL]
15:[IPV4 ADDRESSES]
19:[CONFIG FILE COUNT]
brown@myvis0612:~/linux-lab/unit08-bash$ test -s reports/final-report.txt && echo "FINAL REPORT OK"
FINAL REPORT OK
brown@myvis0612:~/linux-lab/unit08-bash$ sha256sum reports/final-report.txt
e77d98f795faad9992e3beb2a53111042b222bad485109719c4516392a1d7d03  reports/final-report.txt
```
