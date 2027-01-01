Set fso = CreateObject("Scripting.FileSystemObject")
src = fso.GetAbsolutePathName("laporan_bab4\Bab_4_Pembahasan_Rev3.docx")
pdf = fso.GetAbsolutePathName("laporan_bab4\tools\Bab_4_Pembahasan_Rev3.pdf")
Set w = CreateObject("Word.Application")
w.Visible = False
w.DisplayAlerts = 0
Set d = w.Documents.Open(src, False, True)
d.Fields.Update
d.ExportAsFixedFormat pdf, 17, False, 0
pages = d.ComputeStatistics(2)
d.Close False
w.Quit
WScript.Echo "PDF_DONE Pages=" & pages & " Path=" & pdf
