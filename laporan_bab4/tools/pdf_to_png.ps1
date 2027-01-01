param(
    [string]$PdfPath = "laporan_bab4\tools\Bab_4_Pembahasan_Rev3.pdf",
    [string]$OutDir = "laporan_bab4\tools\pdf_pages",
    [string]$Pages = "1,2,9,10,11,35,36,42,43,58,60,82,106"
)

New-Item -ItemType Directory -Path $OutDir -Force | Out-Null

Add-Type -AssemblyName System.Runtime.WindowsRuntime
$null = [Windows.Data.Pdf.PdfDocument, Windows.Data.Pdf, ContentType=WindowsRuntime]
$null = [Windows.Storage.StorageFile, Windows.Storage, ContentType=WindowsRuntime]
$null = [Windows.Storage.Streams.InMemoryRandomAccessStream, Windows.Storage.Streams, ContentType=WindowsRuntime]

$asTaskGeneric = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1'
})[0]

function AwaitOp($op, $resultType) {
    $m = $asTaskGeneric.MakeGenericMethod($resultType)
    $t = $m.Invoke($null, @($op))
    $t.Wait()
    return $t.Result
}

$asTaskAction = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncAction'
})[0]

function AwaitAction($act) {
    $t = $asTaskAction.Invoke($null, @($act))
    $t.Wait()
}

$fullPdf = (Resolve-Path $PdfPath).Path
$file = AwaitOp ([Windows.Storage.StorageFile]::GetFileFromPathAsync($fullPdf)) ([Windows.Storage.StorageFile])
$pdfDoc = AwaitOp ([Windows.Data.Pdf.PdfDocument]::LoadFromFileAsync($file)) ([Windows.Data.Pdf.PdfDocument])

Write-Output "TOTAL_PDF_PAGES=$($pdfDoc.PageCount)"

$reqPages = @()
if ($Pages -eq "ALL") {
    $reqPages = 0..($pdfDoc.PageCount - 1)
} else {
    foreach ($p in ($Pages -split ",")) {
        $n = [int]$p.Trim() - 1
        if ($n -ge 0 -and $n -lt $pdfDoc.PageCount) { $reqPages += $n }
    }
}

foreach ($idx in $reqPages) {
    $page = $pdfDoc.GetPage($idx)
    $stream = New-Object Windows.Storage.Streams.InMemoryRandomAccessStream
    $opts = New-Object Windows.Data.Pdf.PdfPageRenderOptions
    $opts.DestinationWidth = [uint32]([Math]::Round($page.Size.Width * 1.5))
    AwaitAction ($page.RenderToStreamAsync($stream, $opts))
    $reader = New-Object Windows.Storage.Streams.DataReader($stream.GetInputStreamAt(0))
    $len = [uint32]$stream.Size
    $null = AwaitOp ($reader.LoadAsync($len)) ([uint32])
    $bytes = New-Object byte[] $len
    $reader.ReadBytes($bytes)
    $outPath = Join-Path (Resolve-Path $OutDir).Path ("page_{0:D3}.png" -f ($idx + 1))
    [System.IO.File]::WriteAllBytes($outPath, $bytes)
    $reader.Dispose()
    $stream.Dispose()
    $page.Dispose()
    Write-Output "RENDERED: page_$($idx + 1).png"
}
