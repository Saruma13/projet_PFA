Add-Type -AssemblyName System.Drawing
$bureau = [Environment]::GetFolderPath('Desktop')
$src = Join-Path $bureau "figures"
$out = Join-Path $bureau "figures_compress"
$maxW = 1600
$quality = 82

if (Test-Path $out) { Get-ChildItem $out -File | Remove-Item -Force }
New-Item -ItemType Directory -Force -Path $out | Out-Null

$codec = [System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() | Where-Object { $_.MimeType -eq 'image/jpeg' }
$enc = New-Object System.Drawing.Imaging.EncoderParameters(1)
$enc.Param[0] = New-Object System.Drawing.Imaging.EncoderParameter([System.Drawing.Imaging.Encoder]::Quality, [long]$quality)

Get-ChildItem -Path $src -File | Where-Object { $_.Extension -in '.png','.jpg','.jpeg' } | ForEach-Object {
    $img = [System.Drawing.Image]::FromFile($_.FullName)
    $w = $img.Width; $h = $img.Height
    if ($w -gt $maxW) { $nw = $maxW; $nh = [int]($h * $maxW / $w) } else { $nw = $w; $nh = $h }
    $bmp = New-Object System.Drawing.Bitmap($nw, $nh)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.DrawImage($img, 0, 0, $nw, $nh)
    $g.Dispose()
    $bmp.Save((Join-Path $out ($_.BaseName + ".jpg")), $codec, $enc)
    $bmp.Dispose(); $img.Dispose()
}
$c = (Get-ChildItem $out -File | Measure-Object Length -Sum).Sum
Write-Host ("OK - " + (Get-ChildItem $out -File).Count + " fichiers JPG, total " + [math]::Round($c/1MB,1) + " Mo")
Get-ChildItem $out -File | ForEach-Object { Write-Host $_.Name }
