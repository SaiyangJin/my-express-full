$root = 'C:\Users\30580\Desktop\projects\my-express\my-express\my-express'
Set-Location $root
git diff --unified=1 -- '*/resources/application*' | Out-File -FilePath (Join-Path $root '_tmp_yml_diff.txt') -Encoding utf8
Write-Output 'diff dumped'
