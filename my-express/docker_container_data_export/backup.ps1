$ErrorActionPreference = "Stop"

$root = "C:\Users\30580\Desktop\重要资料\db_backup\my-express-docker"
$log  = "$root\backup.log"
$stamp = Get-Date -Format "yyyyMMdd_HHmmss"

# 等 Docker Desktop 就绪(开机时任务可能比 Docker 先启动)
$ready = $false
for ($i = 0; $i -lt 30; $i++) {
    docker info *> $null
    if ($LASTEXITCODE -eq 0) { $ready = $true; break }
    Start-Sleep -Seconds 10
}
if (-not $ready) {
    "$stamp Docker 未就绪,放弃本次备份" | Out-File -Append $log
    exit 1
}

# 让 Redis 同步落一次 RDB,保证 dump.rdb 是完整快照
docker exec my-express-redis-1 redis-cli -a 123456 SAVE
docker exec my-express-redis-2 redis-cli -a 123456 SAVE

$dest1 = "$root\redis-1\$stamp"
$dest2 = "$root\redis-2\$stamp"
New-Item -ItemType Directory -Force -Path $dest1, $dest2 | Out-Null

docker cp my-express-redis-1:/data/. $dest1
docker cp my-express-redis-2:/data/. $dest2

"$stamp 备份完成" | Out-File -Append $log
