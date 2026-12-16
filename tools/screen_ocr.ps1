# GN-082: Read only the subtitle strip piped by video_evidence.py. Windows PowerShell 5.1 + Japanese OCR.
param([int]$Width = 1280, [int]$Height = 152)
$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$null = [Windows.Media.Ocr.OcrEngine, Windows.Foundation, ContentType=WindowsRuntime]
$null = [Windows.Globalization.Language, Windows.Foundation, ContentType=WindowsRuntime]
$null = [Windows.Graphics.Imaging.SoftwareBitmap, Windows.Foundation, ContentType=WindowsRuntime]
$null = [Windows.Graphics.Imaging.BitmapPixelFormat, Windows.Foundation, ContentType=WindowsRuntime]
$language = [Windows.Globalization.Language]::new('ja')
$engine = [Windows.Media.Ocr.OcrEngine]::TryCreateFromLanguage($language)
if ($null -eq $engine) { throw 'Japanese OCR language support is not installed.' }
$asTask = [System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.IsGenericMethod -and $_.GetGenericArguments().Count -eq 1 -and
    $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation' + [char]96 + '1'
} | Select-Object -First 1
$awaitResult = $asTask.MakeGenericMethod([Windows.Media.Ocr.OcrResult])
$stream = [Console]::OpenStandardInput()
$bytes = [byte[]]::new($Width * $Height * 4)
$buffer = [System.Runtime.InteropServices.WindowsRuntime.WindowsRuntimeBufferExtensions]::AsBuffer($bytes)
while ($true) {
    $filled = 0
    while ($filled -lt $bytes.Length) {
        $count = $stream.Read($bytes, $filled, $bytes.Length - $filled)
        if ($count -eq 0) {
            if ($filled) { throw 'Incomplete raw video frame' }
            exit 0
        }
        $filled += $count
    }
    $image = [Windows.Graphics.Imaging.SoftwareBitmap]::CreateCopyFromBuffer(
        $buffer, [Windows.Graphics.Imaging.BitmapPixelFormat]::Bgra8, $Width, $Height)
    try {
        $task = $awaitResult.Invoke($null, @($engine.RecognizeAsync($image)))
        $result = $task.GetAwaiter().GetResult()
        [Console]::WriteLine(($result.Text -replace '\s', ''))
    } finally {
        $image.Dispose()
    }
}
