```bash
# ==================== 74. 通过 SSH 登录 Ubuntu 并设置 Bash 提示符 ====================
# 在 Windows PowerShell 中连接本机 2222 端口。登录后查看默认 Shell，并通过 PROMPT_COMMAND 设置提示符。
PS C:\Users\Administrator> ssh brown@127.0.0.1 -p 2222
brown@127.0.0.1's password:
Welcome to Ubuntu 26.04 LTS (GNU/Linux 7.0.0-44-generic x86_64)
...
brown@myvis0612:~$ nano ~/.bashrc
brown@myvis0612:~$ echo $SHELL
/bin/bash
brown@myvis0612:~$ PROMPT_COMMAND='PS1="\[\e[36m\]\u@\h\[\e[0m\]:\w\$ "'

# ==================== 75. 查看信号并观察 SSH 会话终止 ====================
# kill -l 列出信号。PID 需要替换为实际进程号。向 sshd-session 发送 SIGTERM 后，本次连接关闭，可从 PowerShell 重新登录。
brown@myvis0612:~$ kill -l
 1) SIGHUP       2) SIGINT       3) SIGQUIT      4) SIGILL       5) SIGTRAP
 6) SIGABRT      7) SIGBUS       8) SIGFPE       9) SIGKILL     10) SIGUSR1
11) SIGSEGV     12) SIGUSR2     13) SIGPIPE     14) SIGALRM     15) SIGTERM
...
brown@myvis0612:~$ man 7 single
No manual entry for single in section 7
brown@myvis0612:~$ man 7 signak
No manual entry for signak in section 7
brown@myvis0612:~$ man 7 signal
brown@myvis0612:~$ kill -15 PID
-bash: kill: `PID': not a pid or valid job spec
brown@myvis0612:~$ ps -p PID
error: process ID list syntax error
...
brown@myvis0612:~$ sudo ss -lntp | grep 8080
[sudo: authenticate] Password:
brown@myvis0612:~$ top
top - 08:36:22 up 50 min,  1 user,  load average: 0.17, 0.15, 0.09
Tasks: 103 total,   1 running, 102 sleeping,   0 stopped,   0 zombie
%Cpu(s):  0.0 us,  1.0 sy,  0.0 ni, 98.6 id,  0.0 wa,  0.0 hi,  0.3 si,  0.0 st
MiB Mem :   1642.8 total,    551.9 free,    402.7 used,    837.1 buff/cache
MiB Swap:      0.0 total,      0.0 free,      0.0 used.   1240.1 avail Mem

    PID USER      PR  NI    VIRT    RES    SHR S  %CPU  %MEM     TIME+ COMMAND
...
brown@myvis0612:~$ kill -15 PID 2477
-bash: kill: `PID': not a pid or valid job spec
-bash: kill: (2477) - No such process
brown@myvis0612:~$ ps -p 2477
    PID TTY          TIME CMD
brown@myvis0612:~$ kill -15 2477
-bash: kill: (2477) - No such process
brown@myvis0612:~$ ps -p 1897
    PID TTY          TIME CMD
   1897 ?        00:00:00 sshd-session
brown@myvis0612:~$ kill -15 1897
Connection to 127.0.0.1 closed by remote host.
Connection to 127.0.0.1 closed.
PS C:\Users\Administrator> sudo systemctl start sshd
sudo : 无法将“sudo”项识别为 cmdlet、函数、脚本文件或可运行程序的名称。请检查名称的拼写，如果包括路径，请确保路径正确
...
PS C:\Users\Administrator>  ssh brown@127.0.0.1 -p 2222
brown@127.0.0.1's password:
Welcome to Ubuntu 26.04 LTS (GNU/Linux 7.0.0-44-generic x86_64)

# ==================== 76. 检查 systemd、SSH 和 Cron 服务 ====================
# 先确认 PID 1，再查询服务状态。本机使用 cron.service。停止 Cron 时认证失败，随后查询仍显示运行中。
brown@myvis0612:~$ ps -p 1 -o pid,ppid,comm,args
    PID    PPID COMMAND         COMMAND
      1       0 systemd         /usr/lib/systemd/systemd --switched-root --system --deserialize=55
brown@myvis0612:~$ sshd.service
sshd.service: command not found
brown@myvis0612:~$ sudo systemctl status ssh
[sudo: authenticate] Password:
● ssh.service - OpenBSD Secure Shell server
     Loaded: loaded (/usr/lib/systemd/system/ssh.service; enabled; preset: enabled)
     Active: active (running) since Fri 2026-12-04 07:46:50 UTC; 1h 13min ago
 Invocation: 117583086c17428290c67a6257ae30fd
TriggeredBy: ● ssh.socket
       Docs: man:sshd(8)
...
brown@myvis0612:~$ systemctl status crond
Unit crond.service could not be found.
...
brown@myvis0612:~$  systemctl status cron
● cron.service - Regular background program processing daemon
     Loaded: loaded (/usr/lib/systemd/system/cron.service; enabled; preset: enabled)
     Active: active (running) since Fri 2026-12-04 07:46:42 UTC; 1h 18min ago
 Invocation: 7a1b289cf6884ffcb3ba0eae9f1bd075
       Docs: man:cron(8)
   Main PID: 877 (cron)
      Tasks: 1 (limit: 1891)
...
brown@myvis0612:~$ systemctl stop cron
==== AUTHENTICATING FOR org.freedesktop.systemd1.manage-units ====
Authentication is required to stop 'cron.service'.
Authenticating as: brown
Password:

** (pkttyagent:3043): WARNING **: 09:05:13.082: Unknown line 'polkit-agent-helper-1: pam_authenticate failed: Authentication failure' from helper
==== AUTHENTICATION FAILED ====
Failed to stop cron.service: Access denied
See system logs and 'systemctl status cron.service' for details.
brown@myvis0612:~$ systemctl status cron
● cron.service - Regular background program processing daemon
     Loaded: loaded (/usr/lib/systemd/system/cron.service; enabled; preset: enabled)
     Active: active (running) since Fri 2026-12-04 07:46:42 UTC; 1h 18min ago
...
brown@myvis0612:~$ systemctl enable cron
Synchronizing state of cron.service with SysV service script with /usr/lib/systemd/systemd-sysv-install.
Executing: /usr/lib/systemd/systemd-sysv-install enable cron
...
==== AUTHENTICATION FAILED ====
Reload daemon failed: Access denied
==== AUTHENTICATING FOR org.freedesktop.systemd1.manage-unit-files ====
Authentication is required to manage system service or unit files.
Authenticating as: brown
Password: Failed to enable unit: Connection timed out
brown@myvis0612:~$ sudo systemctl enable cron
Synchronizing state of cron.service with SysV service script with /usr/lib/systemd/systemd-sysv-install.
Executing: /usr/lib/systemd/systemd-sysv-install enable cron
brown@myvis0612:~$ sudo systemctl get-default
graphical.target

# ==================== 77. 核对网络连接、服务清单与启动状态 ====================
# netstat 显示监听端口和 TCP 连接。list-units 查看已加载单元，list-unit-files 查看已安装的单元文件。最后分别检查 SSH 的运行状态和开机启用状态。
brown@myvis0612:~$ netstat -tulnp
(No info could be read for "-p": geteuid()=1000 but you should be root.)
Active Internet connections (only servers)
Proto Recv-Q Send-Q Local Address           Foreign Address         State       PID/Program name
tcp        0      0 127.0.0.53:53           0.0.0.0:*               LISTEN      -
tcp        0      0 127.0.0.54:53           0.0.0.0:*               LISTEN      -
tcp        0      0 0.0.0.0:22              0.0.0.0:*               LISTEN      -
tcp6       0      0 :::22                   :::*                    LISTEN      -
udp        0      0 0.0.0.0:41641           0.0.0.0:*                           -
udp        0      0 127.0.0.54:53           0.0.0.0:*                           -
udp        0      0 127.0.0.53:53           0.0.0.0:*                           -
udp        0      0 10.0.2.15:68            0.0.0.0:*                           -
udp        0      0 127.0.0.1:323           0.0.0.0:*                           -
udp6       0      0 :::41641                :::*                                -
udp6       0      0 ::1:323                 :::*                                -
brown@myvis0612:~$ sudo netstat -tanp
Active Internet connections (servers and established)
Proto Recv-Q Send-Q Local Address           Foreign Address         State       PID/Program name
tcp        0      0 127.0.0.53:53           0.0.0.0:*               LISTEN      467/systemd-resolve
tcp        0      0 127.0.0.54:53           0.0.0.0:*               LISTEN      467/systemd-resolve
tcp        0      0 0.0.0.0:22              0.0.0.0:*               LISTEN      1/systemd
tcp        0      0 10.0.2.15:22            10.0.2.2:55930          ESTABLISHED 2619/sshd-session:
tcp6       0      0 :::22                   :::*                    LISTEN      1/systemd
...
brown@myvis0612:~$ systemctl get-default
graphical.target
brown@myvis0612:~$ systemctl list-units --type=service --all
  UNIT                                                                                      LOAD      ACTIVE   SUB     >
  apparmor.service                                                                          loaded    active   exited  >
  apport-autoreport.service                                                                 loaded    inactive dead    >
  apport.service                                                                            loaded    active   exited  >
  apt-daily-upgrade.service                                                                 loaded    inactive dead    >
  apt-daily.service                                                                         loaded    inactive dead    >
...
brown@myvis0612:~$ systemctl list-unit-files --type=service
UNIT FILE                                    STATE           PRESET
apparmor.service                             enabled         enabled
apport-autoreport.service                    static          -
apport-coredump-hook@.service                static          -
apport-forward@.service                      static          -
apport.service                               enabled         enabled
apt-daily-upgrade.service                    static          -
...
brown@myvis0612:~$ SYSTEMD_COLORS=16 systemctl status ssh
● ssh.service - OpenBSD Secure Shell server
     Loaded: loaded (/usr/lib/systemd/system/ssh.service; enabled; preset: enabled)
     Active: active (running) since Fri 2026-12-04 07:46:50 UTC; 20h ago
 Invocation: 117583086c17428290c67a6257ae30fd
...
brown@myvis0612:~$ SYSTEMD_COLORS=1 systemctl status ssh
● ssh.service - OpenBSD Secure Shell server
     Loaded: loaded (/usr/lib/systemd/system/ssh.service; enabled; preset: enabled)
     Active: active (running) since Fri 2026-12-04 07:46:50 UTC; 20h ago
 Invocation: 117583086c17428290c67a6257ae30fd
...
brown@myvis0612:~$ systemctl is-active ssh
active
brown@myvis0612:~$ systemctl is-enabled ssh
enabled

# ==================== 78. 暂停、恢复和终止后台进程 ====================
# 用 pgrep 和 ps 核对后台 sleep 的 PID。STOP 暂停进程，CONT 使其继续运行。第二次实验中，TERM 成功终止进程，随后 ps 只显示表头。
brown@myvis0612:~$ sleep 600 &
[1] 13004
brown@myvis0612:~$ pgrep -a sleep
13004 sleep 600
brown@myvis0612:~$ ps -ef | grep '[s]leep 600'
brown      13004    2700  0 03:54 pts/0    00:00:00 sleep 600
brown@myvis0612:~$ kill -STOP PID
-bash: kill: `PID': not a pid or valid job spec
brown@myvis0612:~$ kill -STOP 13004

[1]+  Stopped                    sleep 600
brown@myvis0612:~$ kill -CONT 13004
brown@myvis0612:~$ kill -TERN 13004
-bash: kill: TERN: invalid signal specification
...
brown@myvis0612:~$ ps -p 13004
    PID TTY          TIME CMD
  13004 pts/0    00:00:00 sleep
...
brown@myvis0612:~$ sleep 600 &
[2] 14214
[1]   Done                       sleep 600
brown@myvis0612:~$  kill -TERN 14214
-bash: kill: TERN: invalid signal specification
brown@myvis0612:~$ ps -p 14214
    PID TTY          TIME CMD
  14214 pts/0    00:00:00 sleep
brown@myvis0612:~$ kill -TERM 14214
[2]+  Terminated                 sleep 600
brown@myvis0612:~$  ps -p 14214
    PID TTY          TIME CMD

# ==================== 79. 使用 ss 查看监听端口 ====================
# 先查看 TCP 和 UDP 套接字，再限定为监听中的 TCP 套接字，按端口 22 筛选 SSH 监听记录。
brown@myvis0612:~$ ss -tulnp
Netid      State       Recv-Q      Send-Q              Local Address:Port            Peer Address:Port     Process
udp        UNCONN      0           0                         0.0.0.0:41641                0.0.0.0:*
udp        UNCONN      0           0                      127.0.0.54:53                   0.0.0.0:*
udp        UNCONN      0           0                   127.0.0.53%lo:53                   0.0.0.0:*
udp        UNCONN      0           0                10.0.2.15%enp0s3:68                   0.0.0.0:*
udp        UNCONN      0           0                       127.0.0.1:323                  0.0.0.0:*
udp        UNCONN      0           0                            [::]:41641                   [::]:*
udp        UNCONN      0           0                           [::1]:323                     [::]:*
tcp        LISTEN      0           4096                127.0.0.53%lo:53                   0.0.0.0:*
tcp        LISTEN      0           4096                   127.0.0.54:53                   0.0.0.0:*
tcp        LISTEN      0           4096                      0.0.0.0:22                   0.0.0.0:*
tcp        LISTEN      0           4096                         [::]:22                      [::]:*
brown@myvis0612:~$ ss -tlpn
State         Recv-Q        Send-Q               Local Address:Port               Peer Address:Port       Process
LISTEN        0             4096                 127.0.0.53%lo:53                      0.0.0.0:*
LISTEN        0             4096                    127.0.0.54:53                      0.0.0.0:*
LISTEN        0             4096                       0.0.0.0:22                      0.0.0.0:*
LISTEN        0             4096                          [::]:22                         [::]:*
...
brown@myvis0612:~$ ss -tlpn | grep ':22'
LISTEN 0      4096         0.0.0.0:22        0.0.0.0:*
LISTEN 0      4096            [::]:22           [::]:*

# ==================== 80. 启用 IPv4 转发并写入 sysctl 配置 ====================
# 先读取内核参数，再将运行时值从 0 改为 1。写入配置文件后重新加载，输出末尾显示值为 1。
brown@myvis0612:~$ sysctl net.ipv4.ip_forward
net.ipv4.ip_forward = 0
brown@myvis0612:~$ sudo sysctl -w net.ipv4.ip_forward=1
[sudo: authenticate] Password:
net.ipv4.ip_forward = 1
brown@myvis0612:~$ sudo tee /etc/sysctl.d/99-linux-lab.conf > /dev/null <<'EOF'
> net.ipv4.ip_forward = 1
> EOF
brown@myvis0612:~$ sudo sysctl --system
* Applying /usr/lib/sysctl.d/10-apparmor.conf ...
...
net.ipv4.ip_forward = 1

# ==================== 81. 安装 TuneD 并验证虚拟机调优配置 ====================
# 安装前系统找不到 tuned-adm。安装并启动服务后，推荐配置为 virtual-guest。手动切换被拒绝，但查询显示该配置已经生效，且验证通过。
brown@myvis0612:~$ tuned-adm list
Command 'tuned-adm' not found, but can be installed with:
sudo apt install tuned
...
brown@myvis0612:~$ sudo apt install tuned
Installing:
  tuned

Installing dependencies:
  python3-linux-procfs  python3-pyudev  virt-what
...
brown@myvis0612:~$ sudo systemctl enable --now tuned
brown@myvis0612:~$ tuned-adm list
Available profiles:
- accelerator-performance     - Throughput performance based tuning with disabled higher latency STOP states
- atomic-guest                - Optimize virtual guests based on the Atomic variant
- atomic-host                 - Optimize bare metal systems running the Atomic variant
- aws                         - Optimize for aws ec2 instances
...
brown@myvis0612:~$ tuned-adm recommend
virtual-guest
brown@myvis0612:~$ tuned-adm profile virtual-guest
Unable to switch profile: Unauthorized
brown@myvis0612:~$ tuned-adm profile virtual-guest
Unable to switch profile: Unauthorized
brown@myvis0612:~$ tuned-adm active
Current active profile: virtual-guest
brown@myvis0612:~$ tuned-adm verify
Verification succeeded, current system settings match the preset profile.
See TuneD log file ('/var/log/tuned/tuned.log') for details.

# ==================== 82. 检查 httpd 安装尝试与当前服务 ====================
# 普通用户和 sudo 两次调用均未找到 dnf，本次安装未完成。随后列出已加载的服务。
brown@myvis0612:~$ dnf install -y httpd
Command 'dnf' not found, but can be installed with:
sudo apt install dnf
brown@myvis0612:~$ sudo dnf install -y httpd
sudo: 'dnf': command not found
brown@myvis0612:~$ systemctl list-units --type=service
  UNIT                                        LOAD   ACTIVE SUB     DESCRIPTION                                        >
  apparmor.service                            loaded active exited  Load AppArmor profiles
  apport.service                              loaded active exited  automatic crash report generation
  atd.service                                 loaded active running Deferred execution scheduler
  blk-availability.service                    loaded active exited  Availability of block devices
  chrony.service                              loaded active running chrony, an NTP client/server

# ==================== 83. 编写心跳脚本 ====================
# 脚本创建日志目录，启动时输出一条消息，此后每隔 10 秒向 heartbeat.log 追加一条带时间戳的记录。
brown@myvis0612:~$ sudo mkdir -p /usr/local/bin
brown@myvis0612:~$ sudo nano /usr/local/bin/linux-lab-heartbeat.sh
brown@myvis0612:~$ cat /usr/local/bin/linux-lab-heartbeat.sh
#!/bin/bash

LOG_DIR="/var/lib/linux-lab"
LOG_FILE="$LOG_DIR/heartbeat.log"

mkdir -p "$LOG_DIR"

echo "Heartbeat service started"

while true
do
    echo "$(date '+%Y-%m-%d %H:%M:%S') heartbeat" >> "$LOG_FILE"
    sleep 10
done
brown@myvis0612:~$ sudo chmod 755 /usr/local/bin/linux-lab-heartbeat.sh
...
brown@myvis0612:~$ ls -l /usr/local/bin/linux-lab-heartbeat.sh
-rwxr-xr-x 1 root root 229 Dec  5 06:25 /usr/local/bin/linux-lab-heartbeat.sh

# ==================== 84. 创建并启动心跳服务 ====================
# ExecStart 指向心跳脚本，Restart=on-failure 配合 RestartSec=5 设置故障重启。重新加载单元配置后启动服务并核对主进程。
brown@myvis0612:~$ sudo nano /etc/systemd/system/linux-lab-heartbeat.service
brown@myvis0612:~$ cat /etc/systemd/system/linux-lab-heartbeat.service

[Unit]
Description=Linux Lab Heartbeat Service
After=network.target

[Service]
Type=simple
ExecStart=/usr/local/bin/linux-lab-heartbeat.sh
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target
brown@myvis0612:~$ sudo systemctl daemon-reload
...
brown@myvis0612:~$ sudo systemctl start linux-lab-heartbeat.service
brown@myvis0612:~$ systemctl status linux-lab-heartbeat.service
● linux-lab-heartbeat.service - Linux Lab Heartbeat Service
     Loaded: loaded (/etc/systemd/system/linux-lab-heartbeat.service; disabled; preset: enabled)
     Active: active (running) since Sat 2026-12-05 06:41:32 UTC; 6s ago
 Invocation: 15c7b6cfcdf04ae986449df3eb7cd16e
   Main PID: 16128 (linux-lab-heart)
      Tasks: 2 (limit: 1891)
     Memory: 1.7M (peak: 1.9M)
        CPU: 27ms
     CGroup: /system.slice/linux-lab-heartbeat.service
             ├─16128 /bin/bash /usr/local/bin/linux-lab-heartbeat.sh

# ==================== 85. 核对心跳日志并启用开机启动 ====================
# 用 tail 检查脚本写入的心跳，再用 journalctl 查看单元日志。启用服务后，核对启用状态和 multi-user.target.wants 下的符号链接。
brown@myvis0612:~$ sudo tail -f /var/lib/linux-lab/heartbeat.log
2026-12-05 06:41:32 heartbeat
2026-12-05 06:41:42 heartbeat
2026-12-05 06:41:52 heartbeat
2026-12-05 06:42:02 heartbeat
2026-12-05 06:42:12 heartbeat
2026-12-05 06:42:22 heartbeat
^C
^C2026-12-05 06:42:32 heartbeat
^C
...
brown@myvis0612:~$ sudo journalctl -u linux-lab-heartbeat.service -n 20
Dec 05 06:41:32 myvis0612 systemd[1]: Started linux-lab-heartbeat.service - Linux Lab Heartbeat Service.
Dec 05 06:41:32 myvis0612 linux-lab-heartbeat.sh[16128]: Heartbeat service started
brown@myvis0612:~$ sudo journalctl -u linux-lab-heartbeat.service -f
Dec 05 06:41:32 myvis0612 systemd[1]: Started linux-lab-heartbeat.service - Linux Lab Heartbeat Service.
Dec 05 06:41:32 myvis0612 linux-lab-heartbeat.sh[16128]: Heartbeat service started
^V^Cbrown@myvis0612:~$
brown@myvis0612:~$ sudo journalctl -u linux-lab-heartbeat.service -b
Dec 05 06:41:32 myvis0612 systemd[1]: Started linux-lab-heartbeat.service - Linux Lab Heartbeat Service.
Dec 05 06:41:32 myvis0612 linux-lab-heartbeat.sh[16128]: Heartbeat service started
brown@myvis0612:~$ sudo systemctl enable linux-lab-heartbeat.service
Created symlink '/etc/systemd/system/multi-user.target.wants/linux-lab-heartbeat.service' → '/etc/systemd/system/linux-lab-heartbeat.service'.
brown@myvis0612:~$ systemctl is-enabled linux-lab-heartbeat.service
enabled
brown@myvis0612:~$ ls -l /etc/systemd/system/multi-user.target.wants/linux-lab-heartbeat.service
lrwxrwxrwx 1 root root 47 Dec  5 06:43 /etc/systemd/system/multi-user.target.wants/linux-lab-heartbeat.service -> /etc/systemd/system/linux-lab-heartbeat.service

# ==================== 86. 验证故障重启并停用心跳服务 ====================
# 主进程 16128 收到 KILL 信号后，单元进入自动重启状态，随后以 PID 16393 恢复运行。disable --now 同时停止服务并移除开机启动链接。
brown@myvis0612:~$ sudo systemctl kill --signal=KILL linux-lab-heartbeat.service
brown@myvis0612:~$ systemctl status linux-lab-heartbeat.service
● linux-lab-heartbeat.service - Linux Lab Heartbeat Service
     Loaded: loaded (/etc/systemd/system/linux-lab-heartbeat.service; enabled; preset: enabled)
     Active: activating (auto-restart) (Result: signal) since Sat 2026-12-05 06:44:01 UTC; 5s ago
 Invocation: 15c7b6cfcdf04ae986449df3eb7cd16e
    Process: 16128 ExecStart=/usr/local/bin/linux-lab-heartbeat.sh (code=killed, signal=KILL)
   Main PID: 16128 (code=killed, signal=KILL)
...
Dec 05 06:44:06 myvis0612 systemd[1]: linux-lab-heartbeat.service: Scheduled restart job, restart counter is at 1.
brown@myvis0612:~$ systemctl status linux-lab-heartbeat.service
● linux-lab-heartbeat.service - Linux Lab Heartbeat Service
     Loaded: loaded (/etc/systemd/system/linux-lab-heartbeat.service; enabled; preset: enabled)
     Active: active (running) since Sat 2026-12-05 06:44:06 UTC; 21s ago
 Invocation: 8eca292ba4a443ccae0d34af2f1bc95e
   Main PID: 16393 (linux-lab-heart)
...
brown@myvis0612:~$ sudo systemctl disable --now linux-lab-heartbeat.service
Removed '/etc/systemd/system/multi-user.target.wants/linux-lab-heartbeat.service'.
brown@myvis0612:~$ systemctl status linux-lab-heartbeat.service
○ linux-lab-heartbeat.service - Linux Lab Heartbeat Service
     Loaded: loaded (/etc/systemd/system/linux-lab-heartbeat.service; disabled; preset: enabled)
     Active: inactive (dead)
```
