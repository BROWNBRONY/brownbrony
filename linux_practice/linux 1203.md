```bash
# ==================== 72. 核对 Unit 11 的 Cron 调度记录 ====================
# 两条任务均由 root 调度，每分钟分别向两个日志文件追加日期，并将标准错误重定向到标准输出。
# 从 05:24 到 17:47，两条任务各出现 744 次。以下节选首尾记录。
2026-11-30T05:24:01.623251+00:00 myvis0612 CRON[102707]: (root) CMD (/usr/bin/date >> /root/linux-lab/unit11/logs/cron-system.log 2>&1)
2026-11-30T05:24:01.624386+00:00 myvis0612 CRON[102708]: (root) CMD (/usr/bin/date >> /home/brown/linux-lab/unit11/logs/cron-user.log 2>&1)
...
2026-11-30T17:47:01.159890+00:00 myvis0612 CRON[109550]: (root) CMD (/usr/bin/date >> /home/brown/linux-lab/unit11/logs/cron-user.log 2>&1)
2026-11-30T17:47:01.164863+00:00 myvis0612 CRON[109551]: (root) CMD (/usr/bin/date >> /root/linux-lab/unit11/logs/cron-system.log 2>&1)

# ==================== 73. 使用 logger 写入不同设施和级别的日志 ====================
# -p 指定设施和严重级别，-t 将这些消息统一标记为 facility-lab。
root@myvis0612:~/linux-lab/unit11/archive# logger -p local0.info -t facility-lab "local0 information"
root@myvis0612:~/linux-lab/unit11/archive# logger -p local0.warning -t facility-lab "local0 warning"
root@myvis0612:~/linux-lab/unit11/archive# logger -p local0.err -t facility-lab "local0 error"
root@myvis0612:~/linux-lab/unit11/archive# logger -p cron.info -t facility-lab "cron information"
root@myvis0612:~/linux-lab/unit11/archive# logger -p authpriv.warning -t facility-lab "authpriv warning"
root@myvis0612:~/linux-lab/unit11/archive# logger -p daemon.err -t facility-lab "daemon error"

# 按标签查询系统日志。输出包含六条消息，可逐条核对消息正文。
root@myvis0612:~/linux-lab/unit11/archive# journalctl -t facility-lab --no-pager
Nov 30 17:48:07 myvis0612 facility-lab[109576]: local0 information
Nov 30 17:48:07 myvis0612 facility-lab[109586]: local0 warning
Nov 30 17:48:07 myvis0612 facility-lab[109596]: local0 error
Nov 30 17:48:07 myvis0612 facility-lab[109610]: cron information
Nov 30 17:48:07 myvis0612 facility-lab[109620]: authpriv warning
Nov 30 17:48:09 myvis0612 facility-lab[109630]: daemon error
```
