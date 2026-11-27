```bash
# 续接 linux 1119.md 第 71 节。较长的终端输出按需摘录。

# ==================== 72. 准备正则与配置文件样本 ====================
# 在实验目录用 Here Document 写入配置、日志和文本样本。rsyslog 配置写入实验文件。
brown@myvis0612:~/linux-lab/unit09$ cat > data/app.conf <<'EOF'
> # Application configuration
> APP_NAME=inventory
> APP_ENV=production
> APP_PORT=8080
>
> # Database configuration
> DB_HOST=127.0.0.1
> DB_PORT=5432
> DB_USER=appuser
> DB_PASSWORD=example-password
>
> # Feature flags
> FEATURE_CACHE=true
> FEATURE_DEBUG=false
>
> APP_NAME=inventory-worker
> APP_EMPTY=
> EOF

brown@myvis0612:~/linux-lab/unit09$ cat > data/rsyslog.conf <<'EOF'
> # rsyslog configuration
> module(load="imuxsock") # local system logging
> module(load="imjournal") # systemd journal input
>
> # TCP and UDP forwarding
> *.* @@192.0.2.10:514
> authpriv.* /var/log/secure
>
> # Remote UDP target
> *.* @192.0.2.20:514
>
> # End of configuration
> EOF
brown@myvis0612:~/linux-lab/unit09$ cat > data/services.conf <<'EOF'
> http 80/tcp
> https 443/tcp
> ssh 22/tcp
> domain 53/tcp
> domain 53/udp
> syslog 514/udp
> customapp 8080/tcp
> customapp 8080/udp
> highport 12000/tcp
> invalid-entry
> EOF

brown@myvis0612:~/linux-lab/unit09$ cat > data/app.log <<'EOF'
> 2026-11-20 08:00:01 INFO Application started
> 2026-11-20 08:01:12 INFO Database connection established
> 2026-11-20 08:02:31 WARNING Cache response time is high
> 2026-11-20 08:03:04 ERROR Database connection timeout
> 2026-11-20 08:03:05 INFO Retrying database connection
> 2026-11-20 08:03:10 ERROR Database connection failed
> 2026-11-20 08:04:22 INFO Health check passed
> 2026-11-21 09:00:00 INFO Application restarted
> 2026-11-21 09:01:00 WARNING Disk usage is above 80 percent
> 2026-11-21 09:02:00 ERROR Permission denied
> EOF
brown@myvis0612:~/linux-lab/unit09$ cat > data/regular_express.txt <<'EOF'
> The quick brown fox jumps over the lazy dog.
> Open Source is good.
> good food
> god is good
> goood example
> gd and good
> dog and cat
> AxyzxyzxyzxyzC
> This line contains !
> This line contains >
> ess
> esss
> eae
> eve
> eee
> ee
> glad
> good
> gld
> ood
> oot
> EOF

# ==================== 73. 使用 grep 匹配日志和正则表达式 ====================
# 用行首锚点区分数字开头与行内含数字。没有匹配时 grep 可以没有输出。
brown@myvis0612:~/linux-lab/unit09$ grep -n 'ERROR' data/app.log
4:2026-11-20 08:03:04 ERROR Database connection timeout
6:2026-11-20 08:03:10 ERROR Database connection failed
10:2026-11-21 09:02:00 ERROR Permission denied
brown@myvis0612:~/linux-lab/unit09$ grep -n '^#' data/app.conf
1:# Application configuration
6:# Database configuration
12:# Feature flags

brown@myvis0612:~/linux-lab/unit09$ grep -n 'e.e' data/regular_express.txt
13:eae
14:eve
15:eee
brown@myvis0612:~/linux-lab/unit09$ grep -n 'ess*' data/regular_express.txt
11:ess
12:esss
brown@myvis0612:~/linux-lab/unit09$ grep -n 'g[ld]' data/regular_express.txt
6:gd and good
17:glad
19:gld
brown@myvis0612:~/linux-lab/unit09$ grep -n '[A-Z]' data/regular_express.txt
1:The quick brown fox jumps over the lazy dog.
2:Open Source is good.
8:AxyzxyzxyzxyzC
9:This line contains !
10:This line contains >

brown@myvis0612:~/linux-lab/unit09$  grep -n '[^0-9]' data/app.log
1:2026-11-20 08:00:01 INFO Application started
2:2026-11-20 08:01:12 INFO Database connection established
3:2026-11-20 08:02:31 WARNING Cache response time is high
4:2026-11-20 08:03:04 ERROR Database connection timeout
5:2026-11-20 08:03:05 INFO Retrying database connection
6:2026-11-20 08:03:10 ERROR Database connection failed
7:2026-11-20 08:04:22 INFO Health check passed
8:2026-11-21 09:00:00 INFO Application restarted
9:2026-11-21 09:01:00 WARNING Disk usage is above 80 percent
10:2026-11-21 09:02:00 ERROR Permission denied
brown@myvis0612:~/linux-lab/unit09$ grep -n '^[^0-9]' data/app.log
brown@myvis0612:~/linux-lab/unit09$ grep -n '^[0-9]' data/app.log
1:2026-11-20 08:00:01 INFO Application started
2:2026-11-20 08:01:12 INFO Database connection established
3:2026-11-20 08:02:31 WARNING Cache response time is high
4:2026-11-20 08:03:04 ERROR Database connection timeout
5:2026-11-20 08:03:05 INFO Retrying database connection
6:2026-11-20 08:03:10 ERROR Database connection failed
7:2026-11-20 08:04:22 INFO Health check passed
8:2026-11-21 09:00:00 INFO Application restarted
9:2026-11-21 09:01:00 WARNING Disk usage is above 80 percent
10:2026-11-21 09:02:00 ERROR Permission denied
brown@myvis0612:~/linux-lab/unit09$ grep -n 'oo[^t]' data/regular_express.txt
2:Open Source is good.
3:good food
4:god is good
5:goood example
6:gd and good
18:good
20:ood

brown@myvis0612:~/linux-lab/unit09$ grep -n 'go\{2,3\}g' data/regular_express.txt
brown@myvis0612:~/linux-lab/unit09$ grep -n 'go\{2,3\}d' data/regular_express.txt
2:Open Source is good.
3:good food
4:god is good
5:goood example
6:gd and good
18:good
brown@myvis0612:~/linux-lab/unit09$ grep -n 'go\{1,3\}g' data/regular_express.txt
brown@myvis0612:~/linux-lab/unit09$ grep -n 'go\{1,3\}d' data/regular_express.txt
2:Open Source is good.
3:good food
4:god is good
5:goood example
6:gd and good
18:good
brown@myvis0612:~/linux-lab/unit09$ grep -n 'go\{2\}g' data/regular_express.txt
brown@myvis0612:~/linux-lab/unit09$ grep -n 'go\{2\}d' data/regular_express.txt
2:Open Source is good.
3:good food
4:god is good
6:gd and good
18:good
brown@myvis0612:~/linux-lab/unit09$ grep -n 'go\{2,\}d' data/regular_express.txt
2:Open Source is good.
3:good food
4:god is good
5:goood example
6:gd and good
18:good

brown@myvis0612:~/linux-lab/unit09$ grep -n '[[:digit:]]' data/regular_express.txt

brown@myvis0612:~/linux-lab/unit09$ grep -n '^https\?' /etc/services
39:http         80/tcp          www             # WorldWideWeb HTTP
83:https                443/tcp                         # http protocol over TLS/SSL
84:https                443/udp                         # HTTP/3
267:http-alt    8080/tcp        webcache        # WWW caching service
brown@myvis0612:~/linux-lab/unit09$ grep -n '^https\?[[:blank:]]' /etc/services
39:http         80/tcp          www             # WorldWideWeb HTTP
83:https                443/tcp                         # http protocol over TLS/SSL
84:https                443/udp                         # HTTP/3
brown@myvis0612:~/linux-lab/unit09$ grep -n '^http[[:blank:]]\+80' /etc/services
39:http         80/tcp          www             # WorldWideWeb HTTP

brown@myvis0612:~/linux-lab/unit09$ grep -n '\*' ~/linux-lab/unit09/data/star_test.txt
1:service*one 80/tcp
2:port*8080 8080/tcp
brown@myvis0612:~/linux-lab/unit09$ grep -n '[[:alpha:]]\*' ~/linux-lab/unit09/data/star_test.txt
1:service*one 80/tcp
2:port*8080 8080/tcp

brown@myvis0612:~/linux-lab/unit09$ grep -n '^[0-9][A-Z]' data/sim_services.txt
9:1A-service      9101/tcp        leading-digit-upper
10:2B-agent        9102/tcp        leading-digit-upper
11:9Z-monitor      9103/tcp        leading-digit-upper

# ==================== 74. 用 sed 和 awk 筛选、替换与清理文本 ====================
# sed 默认会输出处理后的每行。-n 关闭默认输出，p 打印内容，= 打印行号。-i 会改写文件，因此先备份实验配置。
brown@myvis0612:~/linux-lab/unit09$ sed 's/inventory/warehouse/g' data/app.conf
# Application configuration
APP_NAME=warehouse
APP_ENV=production
APP_PORT=8080
# Database configuration
DB_HOST=127.0.0.1
DB_PORT=5432
DB_USER=appuser
DB_PASSWORD=example-password
# Feature flags
FEATURE_CACHE=true
FEATURE_DEBUG=false
APP_NAME=warehouse-worker
APP_EMPTY=
brown@myvis0612:~/linux-lab/unit09$ sed 's/inventory/warehouse/' data/app.conf
# Application configuration
APP_NAME=warehouse
APP_ENV=production
APP_PORT=8080
# Database configuration
DB_HOST=127.0.0.1
DB_PORT=5432
DB_USER=appuser
DB_PASSWORD=example-password
# Feature flags
FEATURE_CACHE=true
FEATURE_DEBUG=false
APP_NAME=warehouse-worker
APP_EMPTY=
brown@myvis0612:~/linux-lab/unit09$ sed -n '1,5p' data/app.conf
# Application configuration
APP_NAME=inventory
APP_ENV=production
APP_PORT=8080
brown@myvis0612:~/linux-lab/unit09$ sed -n '/APP_/p' data/app.conf
APP_NAME=inventory
APP_ENV=production
APP_PORT=8080
APP_NAME=inventory-worker
APP_EMPTY=
brown@myvis0612:~/linux-lab/unit09$ sed -n '/Database configuration/,/Feature flags/p' data/app.conf
# Database configuration
DB_HOST=127.0.0.1
DB_PORT=5432
DB_USER=appuser
DB_PASSWORD=example-password
# Feature flags

brown@myvis0612:~/linux-lab/unit09$ sed -n '1,5p' data/app.conf
# Application configuration
APP_NAME=inventory
APP_ENV=production
APP_PORT=8080
brown@myvis0612:~/linux-lab/unit09$ sed '/^#/d' data/app.conf
APP_NAME=inventory
APP_ENV=production
APP_PORT=8080
DB_HOST=127.0.0.1
DB_PORT=5432
DB_USER=appuser
DB_PASSWORD=example-password
FEATURE_CACHE=true
FEATURE_DEBUG=false
APP_NAME=inventory-worker
APP_EMPTY=
brown@myvis0612:~/linux-lab/unit09$ sed '/^$/d' data/app.conf
# Application configuration
APP_NAME=inventory
APP_ENV=production
APP_PORT=8080
# Database configuration
DB_HOST=127.0.0.1
DB_PORT=5432
DB_USER=appuser
DB_PASSWORD=example-password
# Feature flags
FEATURE_CACHE=true
FEATURE_DEBUG=false
APP_NAME=inventory-worker
APP_EMPTY=
brown@myvis0612:~/linux-lab/unit09$ sed '/^[[:space:]]*$/d' data/app.conf
# Application configuration
APP_NAME=inventory
APP_ENV=production
APP_PORT=8080
# Database configuration
DB_HOST=127.0.0.1
DB_PORT=5432
DB_USER=appuser
DB_PASSWORD=example-password
# Feature flags
FEATURE_CACHE=true
FEATURE_DEBUG=false
APP_NAME=inventory-worker
APP_EMPTY=

brown@myvis0612:~/linux-lab/unit09$ sed -n '/ERROR/{=;p}' data/app.log
4
2026-11-20 08:03:04 ERROR Database connection timeout
6
2026-11-20 08:03:10 ERROR Database connection failed
10
2026-11-21 09:02:00 ERROR Permission denied
brown@myvis0612:~/linux-lab/unit09$ grep -n 'ERROR' data/app.log
4:2026-11-20 08:03:04 ERROR Database connection timeout
6:2026-11-20 08:03:10 ERROR Database connection failed
10:2026-11-21 09:02:00 ERROR Permission denied
brown@myvis0612:~/linux-lab/unit09$ awk '/ERROR/ { print NR ": " $0 }' data/app.log
4: 2026-11-20 08:03:04 ERROR Database connection timeout
6: 2026-11-20 08:03:10 ERROR Database connection failed
10: 2026-11-21 09:02:00 ERROR Permission denied

brown@myvis0612:~/linux-lab/unit09$ cp data/app.conf backup/app.conf.before

brown@myvis0612:~/linux-lab/unit09$ sed -i 's/production/staging/g' data/app.conf
brown@myvis0612:~/linux-lab/unit09$ cat data/app.conf
# Application configuration
APP_NAME=inventory
APP_ENV=staging
APP_PORT=8080
# Database configuration
DB_HOST=127.0.0.1
DB_PORT=5432
DB_USER=appuser
DB_PASSWORD=example-password
# Feature flags
FEATURE_CACHE=true
FEATURE_DEBUG=false
APP_NAME=inventory-worker
APP_EMPTY=

# ==================== 75. 比较脚本执行方式与 source ====================
# 直接执行脚本使用其解释器声明。用 bash 或 sh 调用会显式选择解释器。source 在当前 Shell 执行，所以脚本里的 cd 会改变当前目录。
brown@myvis0612:~/linux-lab/unit09$ cat > bin/myid.sh <<'EOF'
> #!/bin/bash
> # Program: Display account information
> # Author: Linux Lab
>
> echo "This script will show your account messages."
> echo "The 'id' command output is:"
> id
>
> echo "Your user's home is: ${HOME}"
> echo "Your history record: ${HISTSIZE}"
>
> echo "Your command aliases:"
> alias
>
> echo "Your home directory filenames:"
> ls -la "${HOME}"
> EOF

brown@myvis0612:~/linux-lab/unit09$ ./bin/myid.sh
This script will show your account messages.
The 'id' command output is:
uid=1000(brown) gid=1000(brown) groups=1000(brown),4(adm),24(cdrom),27(sudo),30(dip),46(plugdev),100(users),101(lxd)
Your user's home is: /home/brown
Your history record:
Your command aliases:
Your home directory filenames:
total 72
drwxr-x---  8 brown brown  4096 Nov 13 08:23 .
drwxr-xr-x  8 root  root   4096 Nov  7 02:31 ..
-rw-------  1 brown brown    78 Oct 14 08:07 .bash_history

brown@myvis0612:~/linux-lab/unit09$ mkdir -p ~/bin
brown@myvis0612:~/linux-lab/unit09$ cp bin/myid.sh ~/bin/myid.sh
brown@myvis0612:~/linux-lab/unit09$ chmod 755 ~/bin/myid.sh
brown@myvis0612:~/linux-lab/unit09$ echo 'export PATH="$HOME/bin:$PATH"' >> ~/.bashrc
brown@myvis0612:~/linux-lab/unit09$ source ~/.bashrc
brown@myvis0612:~/linux-lab/unit09$ command -v myid.sh
/home/brown/bin/myid.sh

brown@myvis0612:~/linux-lab/unit09$ cat > bin/gototmp.sh <<'EOF'
> #!/bin/bash
> cd /tmp
> pwd
> EOF
brown@myvis0612:~/linux-lab/unit09$ chmod 755 bin/gototmp.sh
brown@myvis0612:~/linux-lab/unit09$ pwd
/home/brown/linux-lab/unit09
n/gototmp.sh
brown@myvis0612:~/linux-lab/unit09$ ./bin/gototmp.sh
/tmp
brown@myvis0612:~/linux-lab/unit09$ pwd
/home/brown/linux-lab/unit09

brown@myvis0612:~/linux-lab/unit09$ source bin/gototmp.sh
/tmp
brown@myvis0612:/tmp$ pwd
/tmp

# ==================== 76. 检查账户、组与密码期限 ====================
# 用 id 查看组成员关系。系统账户可设置 nologin，多用于服务。chage -l 用于查看密码与账户有效期。
root@myvis0612:~/linux-lab/unit10# id c10_dev02
uid=1006(c10_dev02) gid=1011(c10_dev02) groups=1011(c10_dev02),1007(c10_dev)
root@myvis0612:~/linux-lab/unit10# id c10_dev03
uid=1007(c10_dev03) gid=1012(c10_dev03) groups=1012(c10_dev03),1007(c10_dev)
root@myvis0612:~/linux-lab/unit10# id c10_test01
uid=1008(c10_test01) gid=1013(c10_test01) groups=1013(c10_test01),1008(c10_test)
root@myvis0612:~/linux-lab/unit10# id c10_test02
uid=1009(c10_test02) gid=1014(c10_test02) groups=1014(c10_test02),1008(c10_test)
root@myvis0612:~/linux-lab/unit10# id c10_ops01
uid=1010(c10_ops01) gid=1015(c10_ops01) groups=1015(c10_ops01),1009(c10_ops)
root@myvis0612:~/linux-lab/unit10# id c10_ops02
uid=1011(c10_ops02) gid=1016(c10_ops02) groups=1016(c10_ops02),1009(c10_ops)

root@myvis0612:~/linux-lab/unit10# useradd --system --no-create-home --shell /usr/sbin/nologin c10_backup
bin/nologin c10_deploy
root@myvis0612:~/linux-lab/unit10# useradd --system --no-create-home --shell /usr/sbin/nologin c10_deploy
root@myvis0612:~/linux-lab/unit10# useradd --system --no-create-home --shell /usr/sbin/nologin c10_monitor
root@myvis0612:~/linux-lab/unit10# id c10_backup
uid=999(c10_backup) gid=983(c10_backup) groups=983(c10_backup)
root@myvis0612:~/linux-lab/unit10# id c10_deploy
uid=995(c10_deploy) gid=982(c10_deploy) groups=982(c10_deploy)
root@myvis0612:~/linux-lab/unit10# id c10_monitor
uid=994(c10_monitor) gid=981(c10_monitor) groups=981(c10_monitor)

root@myvis0612:~/linux-lab/unit10# chage -l c10_dev01
Last password change                                    : Nov 24, 2026
Password expires                                        : May 23, 2027
Password inactive                                       : never
Account expires                                         : never
Minimum number of days between password change          : 5
Maximum number of days between password change          : 180
Number of days of warning before password expires       : 14

root@myvis0612:~/linux-lab/unit10# chage -l c10_dev02
Last password change                                    : password must be changed
Password expires                                        : password must be changed
Password inactive                                       : password must be changed
Account expires                                         : never
Minimum number of days between password change          : 0
Maximum number of days between password change          : 99999
Number of days of warning before password expires       : 7

# ==================== 77. 检查删除账户后的文件归属与恢复失败 ====================
# 文件所有权按数字 UID 和 GID 保存。恢复尝试因 UID 变量为空而失败。后续批量创建记录显示旧 UID 1012 已分配给 c10_batch01。
root@myvis0612:~/linux-lab/unit10# id c10_recover | tee /root/linux-lab/unit10/results/recovery-id.txt
uid=1012(c10_recover) gid=1017(c10_recovery) groups=1017(c10_recovery)

root@myvis0612:~/linux-lab/unit10# userdel c10_recover

root@myvis0612:~/linux-lab/unit10# ls -ln /home/c10_recover
total 4
drwxr-xr-x 2 0 0 4096 Nov 25 07:14 project
root@myvis0612:~/linux-lab/unit10# find /home/c10_recover -nouser -o -nogroup
/home/c10_recover
/home/c10_recover/.bash_logout

root@myvis0612:~/linux-lab/unit10# useradd -u "$REC_UID" -g "$REC_GID" \
>     -M -d /home/c10_recover -s /bin/bash c10_recover
useradd: invalid user ID ''
root@myvis0612:~/linux-lab/unit10# id c10_recover
id: 'c10_recover': no such user
root@myvis0612:~/linux-lab/unit10# REC_UID=$(cat /root/linux-lab/unit10/results/recovery-uid.txt)
cat: /root/linux-lab/unit10/results/recovery-uid.txt: No such file or directory

# ==================== 78. 批量创建 10 个实验账户 ====================
# 运行批量创建脚本后，核验组成员并抽查首尾账户。
root@myvis0612:~/linux-lab/unit10# /root/linux-lab/unit10/create_users.sh
已创建：c10_batch01
已创建：c10_batch02
已创建：c10_batch03
已创建：c10_batch04
已创建：c10_batch05
已创建：c10_batch06
已创建：c10_batch07
已创建：c10_batch08
已创建：c10_batch09
已创建：c10_batch10
批量账号创建完成
root@myvis0612:~/linux-lab/unit10# getent group c10_batch
c10_batch:x:1018:c10_batch01,c10_batch02,c10_batch03,c10_batch04,c10_batch05,c10_batch06,c10_batch07,c10_batch08,c10_batch09,c10_batch10
root@myvis0612:~/linux-lab/unit10# id c10_batch01
uid=1012(c10_batch01) gid=1019(c10_batch01) groups=1019(c10_batch01),1018(c10_batch)
root@myvis0612:~/linux-lab/unit10# id c10_batch10
uid=1021(c10_batch10) gid=1028(c10_batch10) groups=1028(c10_batch10),1018(c10_batch)

# ==================== 79. 比较 umask 并检查新用户模板 ====================
# umask 从新建对象请求的权限中屏蔽相应位。新用户主目录可从 /etc/skel 复制默认配置。
root@myvis0612:~/linux-lab/unit10# umask
0022
root@myvis0612:~/linux-lab/unit10# umask -S
u=rwx,g=rx,o=rx
root@myvis0612:~/linux-lab/unit10# umask 0027
root@myvis0612:~/linux-lab/unit10# mkdir -p /root/linux-lab/unit10/umask-test
root@myvis0612:~/linux-lab/unit10# cd /root/linux-lab/unit10/umask-test
root@myvis0612:~/linux-lab/unit10/umask-test# touch testfile
root@myvis0612:~/linux-lab/unit10/umask-test# mkdir testdir
root@myvis0612:~/linux-lab/unit10/umask-test# ls -ld testfile testdir
drwxr-x--- 2 root root 4096 Nov 26 06:12 testdir
-rw-r----- 1 root root    0 Nov 26 06:12 testfile
root@myvis0612:~/linux-lab/unit10/umask-test# stat -c '%A %a %n' testfile testdir
-rw-r----- 640 testfile
drwxr-x--- 750 testdir
root@myvis0612:~/linux-lab/unit10/umask-test# umask 0007
root@myvis0612:~/linux-lab/unit10/umask-test# touch devfile
root@myvis0612:~/linux-lab/unit10/umask-test# mkdir devdir
root@myvis0612:~/linux-lab/unit10/umask-test# stat -c '%A %a %n' devfile devdir
-rw-rw---- 660 devfile
drwxrwx--- 770 devdir

root@myvis0612:~/linux-lab/unit10/umask-test# useradd -m -s /bin/bash c10_skeltest
root@myvis0612:~/linux-lab/unit10/umask-test# ls -la /home/c10_skeltest
total 24
drwxr-x---  3 c10_skeltest c10_skeltest 4096 Nov 26 06:50 .
drwxr-xr-x 27 root         root         4096 Nov 26 06:50 ..
-rw-r--r--  1 c10_skeltest c10_skeltest  220 Feb 13  2026 .bash_logout
-rw-r--r--  1 c10_skeltest c10_skeltest 4025 Nov 26 06:50 .bashrc
-rw-r--r--  1 c10_skeltest c10_skeltest  807 Feb 13  2026 .profile
drwxrwx---  2 c10_skeltest c10_skeltest 4096 Nov 26 06:49 bin
root@myvis0612:~/linux-lab/unit10/umask-test# ls -ld /home/c10_skeltest/bin
drwxrwx--- 2 c10_skeltest c10_skeltest 4096 Nov 26 06:49 /home/c10_skeltest/bin
root@myvis0612:~/linux-lab/unit10/umask-test# grep -nE 'HISTSIZE|HISTFILESIZE|alias (cp|mv|rm)' \
>     /home/c10_skeltest/.bashrc
18:# for setting history length see HISTSIZE and HISTFILESIZE in bash(1)
19:HISTSIZE=1000
20:HISTFILESIZE=2000
120:export HISTSIZE=10000
121:export HISTFILESIZE=10000
123:alias cp='cp -i'
124:alias mv='mv -i'

# ==================== 80. 核对角色的 sudo 授权 ====================
# 用 visudo 检查语法，再对照运维账户和开发账户列出的授权。
root@myvis0612:~/linux-lab/unit10/umask-test# visudo -c
/etc/sudoers: parsed OK
root@myvis0612:~/linux-lab/unit10/umask-test# sudo -l -U c10_ops01
User c10_ops01 may run the following commands on myvis0612:
    (root) /usr/bin/systemctl status cron
root@myvis0612:~/linux-lab/unit10/umask-test# sudo -l -U c10_dev01
User c10_dev01 is not allowed to run sudo on myvis0612.

# ==================== 81. 验证 setgid、ACL mask 与默认继承 ====================
# setgid 让新对象继承父目录的组。ACL mask 限制命名用户和组类条目的有效权限。默认 ACL 影响之后创建的对象。
root@myvis0612:~/linux-lab/unit10/umask-test# chmod 2770 /srv/c10_project
root@myvis0612:~/linux-lab/unit10/umask-test# ls -ld /srv/c10_project
drwxrws--- 2 root c10_dev 4096 Nov 26 07:46 /srv/c10_project
root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_dev01 touch /srv/c10_project/dev01.txt
root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_dev02 touch /srv/c10_project/dev02.txt
root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_dev01 mkdir /srv/c10_project/dev01_dir
root@myvis0612:~/linux-lab/unit10/umask-test# ls -l /srv/c10_project
total 4
-rw-r----- 1 c10_dev01 c10_dev    0 Nov 26 08:08 dev01.txt
drwxr-s--- 2 c10_dev01 c10_dev 4096 Nov 26 08:09 dev01_dir
-rw-r----- 1 c10_dev02 c10_dev    0 Nov 26 08:08 dev02.txt

root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_dev01 ls /srv/c10_project
dev01.txt  dev01_dir  dev02.txt
root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_test01 ls /srv/c10_project
ls: cannot open directory '/srv/c10_project': Permission denied
root@myvis0612:~/linux-lab/unit10/umask-test# findmnt -T /srv/c10_project

root@myvis0612:~/linux-lab/unit10/umask-test# setfacl -m u:c10_test01:rx /srv/c10_project
root@myvis0612:~/linux-lab/unit10/umask-test# getfacl /srv/c10_project
getfacl: Removing leading '/' from absolute path names
# file: srv/c10_project
# owner: root
# group: c10_dev
# flags: -s-
user::rwx
user:c10_test01:r-x
group::rwx
mask::rwx
other::---

root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_test01 touch /srv/c10_project/test.txt
touch: cannot touch '/srv/c10_project/test.txt': Permission denied

root@myvis0612:~/linux-lab/unit10/umask-test# setfacl -m m::x /srv/c10_project
root@myvis0612:~/linux-lab/unit10/umask-test# getfacl /srv/c10_project
getfacl: Removing leading '/' from absolute path names
# file: srv/c10_project
# owner: root
# group: c10_dev
# flags: -s-
user::rwx
user:c10_test01:r-x             #effective:--x
group::rwx                      #effective:--x
mask::--x
other::---

root@myvis0612:~/linux-lab/unit10/umask-test# setfacl -m m::rwx /srv/c10_project
root@myvis0612:~/linux-lab/unit10/umask-test# getfacl /srv/c10_project/
getfacl: Removing leading '/' from absolute path names
# file: srv/c10_project/
# owner: root
# group: c10_dev
# flags: -s-
user::rwx
user:c10_test01:r-x
group::rwx
mask::rwx

root@myvis0612:~/linux-lab/unit10/umask-test# setfacl -m d:u:c10_test01:rx /srv/c10_project
root@myvis0612:~/linux-lab/unit10/umask-test# setfacl -m d:u:c10_ops01:rx /srv/c10_project
root@myvis0612:~/linux-lab/unit10/umask-test# getfacl /srv/c10_project
getfacl: Removing leading '/' from absolute path names
# file: srv/c10_project
# owner: root
# group: c10_dev
# flags: -s-
user::rwx
user:c10_test01:r-x
user:c10_ops01:r-x
user:c10_ops02:---
group::rwx
mask::rwx
other::---
default:user::rwx
default:user:c10_test01:r-x
default:user:c10_ops01:r-x
default:group::rwx
default:mask::rwx

root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_dev01 touch /srv/c10_project/newfile.txt
root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_dev01 mkdir /srv/c10_project/newdir
root@myvis0612:~/linux-lab/unit10/umask-test# getfacl /srv/c10_project/newfile.txt
getfacl: Removing leading '/' from absolute path names
# file: srv/c10_project/newfile.txt
# owner: c10_dev01
# group: c10_dev
user::rw-
user:c10_test01:r-x             #effective:r--
user:c10_ops01:r-x              #effective:r--
group::rwx                      #effective:rw-
mask::rw-
other::---
root@myvis0612:~/linux-lab/unit10/umask-test# getfacl /srv/c10_project/newdir
getfacl: Removing leading '/' from absolute path names
# file: srv/c10_project/newdir
# owner: c10_dev01
# group: c10_dev
# flags: -s-
user::rwx
user:c10_test01:r-x
user:c10_ops01:r-x
group::rwx
mask::rwx
other::---
default:user::rwx
default:user:c10_test01:r-x
default:user:c10_ops01:r-x
default:group::rwx

root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_test01 cat /srv/c10_project/newfile.txt
root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_test01 touch /srv/c10_project/newfile2.txt
touch: cannot touch '/srv/c10_project/newfile2.txt': Permission denied
root@myvis0612:~/linux-lab/unit10/umask-test# setfacl -x u:c10_test01 /srv/c10_project
root@myvis0612:~/linux-lab/unit10/umask-test# setfacl -x d:u:c10_test01 /srv/c10_project

# ==================== 82. 验证系统用户、自定义主目录与目录访问 ====================
# 用 getent 和 id 核对身份，再以各实验账户运行 ls 验证实际目录访问。
root@myvis0612:~/linux-lab/unit10/umask-test# groupadd --system c10_sysgroup
root@myvis0612:~/linux-lab/unit10/umask-test# useradd --system --no-create-home \
>     --shell /usr/sbin/nologin \
>     --gid c10_sysgroup c10_sysuser1
root@myvis0612:~/linux-lab/unit10/umask-test# useradd --system --no-create-home \
>     --shell /usr/sbin/nologin \
>     --gid c10_sysgroup c10_sysuser2
root@myvis0612:~/linux-lab/unit10/umask-test# useradd --system --no-create-home \
>     --shell /usr/sbin/nologin \
>     --gid c10_sysgroup c10_sysuser3
root@myvis0612:~/linux-lab/unit10/umask-test# getent group c10_sysgroup
c10_sysgroup:x:980:
root@myvis0612:~/linux-lab/unit10/umask-test# id c10_sysuser1
uid=993(c10_sysuser1) gid=980(c10_sysgroup) groups=980(c10_sysgroup)
root@myvis0612:~/linux-lab/unit10/umask-test# id c10_sysuser2
uid=992(c10_sysuser2) gid=980(c10_sysgroup) groups=980(c10_sysgroup)
root@myvis0612:~/linux-lab/unit10/umask-test# id c10_sysuser3
uid=991(c10_sysuser3) gid=980(c10_sysgroup) groups=980(c10_sysgroup)
root@myvis0612:~/linux-lab/unit10/umask-test# mkdir -p /remote
root@myvis0612:~/linux-lab/unit10/umask-test# useradd -m \
>     -d /remote/c10_remote \
>     -s /bin/bash \
>     c10_remote

root@myvis0612:~/linux-lab/unit10/umask-test# ls -ld /remote/c10_remote
drwxr-x--- 3 c10_remote c10_remote 4096 Nov 27 06:12 /remote/c10_remote
root@myvis0612:~/linux-lab/unit10/umask-test# mkdir -p /opt/c10_sysdir
root@myvis0612:~/linux-lab/unit10/umask-test# chown root:c10_sysgroup /opt/c10_sysdir
root@myvis0612:~/linux-lab/unit10/umask-test# chmod 2770 /opt/c10_sysdir
root@myvis0612:~/linux-lab/unit10/umask-test# ls -ld /opt/c10_sysdir
drwxrws--- 2 root c10_sysgroup 4096 Nov 27 06:26 /opt/c10_sysdir
root@myvis0612:~/linux-lab/unit10/umask-test# setfacl -m u:c10_remote:rx /opt/c10_sysdir
root@myvis0612:~/linux-lab/unit10/umask-test# setfacl -m d:u:c10_remote:rx /opt/c10_sysdir
root@myvis0612:~/linux-lab/unit10/umask-test# setfacl -m u:c10_sysuser3:--- /opt/c10_sysdir
root@myvis0612:~/linux-lab/unit10/umask-test# getfacl /opt/c10_sysdir
getfacl: Removing leading '/' from absolute path names
# file: opt/c10_sysdir
# owner: root
# group: c10_sysgroup
# flags: -s-
user::rwx
user:c10_sysuser3:---
user:c10_remote:r-x
group::rwx

root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_sysuser1 ls /opt/c10_sysdir
root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_sysuser2 ls /opt/c10_sysdir
root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_sysuser3 ls /opt/c10_sysdir
ls: cannot open directory '/opt/c10_sysdir': Permission denied
root@myvis0612:~/linux-lab/unit10/umask-test# sudo -u c10_remote ls /opt/c10_sysdir

# ==================== 83. 批量创建 30 个账户并核验 ====================
# 摘录批量创建结果，再抽查首尾账户、附加组和密码文件权限。
root@myvis0612:~/linux-lab/unit10/umask-test# /root/linux-lab/unit10/create_30_users.sh
已创建 c10_myuser01
已创建 c10_myuser02
已创建 c10_myuser03
# 中间创建记录略。
已创建 c10_myuser30
账号创建完成
root@myvis0612:~/linux-lab/unit10/umask-test# getent passwd c10_myuser09
c10_myuser09:x:1033:1041::/home/c10_myuser09:/bin/bash
root@myvis0612:~/linux-lab/unit10/umask-test# getent passwd c10_myuser01
c10_myuser01:x:1025:1033::/home/c10_myuser01:/bin/bash
root@myvis0612:~/linux-lab/unit10/umask-test# getent passwd c10_myuser30
c10_myuser30:x:1054:1062::/home/c10_myuser30:/bin/bash
root@myvis0612:~/linux-lab/unit10/umask-test# getent group c10_mygroup
c10_mygroup:x:1032:c10_myuser01,c10_myuser02,c10_myuser03,c10_myuser04,c10_myuser05,c10_myuser06,c10_myuser07,c10_myuser08,c10_myuser09,c10_myuser10,c10_myuser11,c10_myuser12,c10_myuser13,c10_myuser14,c10_myuser15,c10_myuser16,c10_myuser17,c10_myuser18,c10_myuser19,c10_myuser20,c10_myuser21,c10_myuser22,c10_myuser23,c10_myuser24,c10_myuser25,c10_myuser26,c10_myuser27,c10_myuser28,c10_myuser29,c10_myuser30
root@myvis0612:~/linux-lab/unit10/umask-test# wc -l /root/linux-lab/unit10/account.password
30 /root/linux-lab/unit10/account.password
root@myvis0612:~/linux-lab/unit10/umask-test# stat -c '%a %U %G %n' /root/linux-lab/unit10/account.password
600 root root /root/linux-lab/unit10/account.password

# ==================== 84. 排查无主文件并完成账户审计 ====================
# 检查当前文件系统上的无主文件，再检查实验目录中无主或无组的条目。原记录中这两条命令均无输出。
root@myvis0612:~/linux-lab/unit10/umask-test# find / -xdev -nouser -print 2>/dev/null
root@myvis0612:~/linux-lab/unit10/umask-test# find /home /remote /srv /opt \
>     \( -nouser -o -nogroup \) \
>     -print 2>/dev/null

# 复查项目目录与系统用户目录的访问 ACL 和默认 ACL。
root@myvis0612:~/linux-lab/unit10/umask-test# getfacl /srv/c10_project
getfacl: Removing leading '/' from absolute path names
# file: srv/c10_project
# owner: root
# group: c10_dev
# flags: -s-
user::rwx
user:c10_ops01:r-x
user:c10_ops02:---
group::rwx
mask::rwx
other::---
default:user::rwx
default:user:c10_ops01:r-x
default:group::rwx
default:mask::rwx
default:other::---

root@myvis0612:~/linux-lab/unit10/umask-test# getfacl /opt/c10_sysdir
getfacl: Removing leading '/' from absolute path names
# file: opt/c10_sysdir
# owner: root
# group: c10_sysgroup
# flags: -s-
user::rwx
user:c10_sysuser3:---
user:c10_remote:r-x
group::rwx
mask::rwx
other::---
default:user::rwx
default:user:c10_remote:r-x
default:group::rwx
default:mask::rwx
default:other::---

# 将审计输出保存到文件，再用 less 查看。
root@myvis0612:~/linux-lab/unit10/umask-test# /root/linux-lab/unit10/account_audit.sh \
>     > /root/linux-lab/unit10/results/account-audit.txt
root@myvis0612:~/linux-lab/unit10/umask-test# less /root/linux-lab/unit10/results/account-audit.txt
```
