import csv
import os
import re
import struct
import docx
from docx.shared import Cm, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.section import WD_ORIENT, WD_SECTION
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import qn, nsdecls

# ---------------------------------------------------------------------------
# Helpers: PNG dimensions & Word XML formatting
# ---------------------------------------------------------------------------
def get_png_size(path):
    with open(path, "rb") as f:
        header = f.read(24)
    if len(header) < 24 or header[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError(f"Not a valid PNG: {path}")
    w, h = struct.unpack(">II", header[16:24])
    return w, h


def set_cell_run_font(run, size_pt=12, bold=False, italic=False, name="Times New Roman"):
    run.font.name = name
    run.font.size = Pt(size_pt)
    run.bold = bold
    run.italic = italic
    run.font.color.rgb = RGBColor(0, 0, 0)
    rPr = run._element.get_or_add_rPr()
    rFonts = rPr.find(qn("w:rFonts"))
    if rFonts is None:
        rFonts = OxmlElement("w:rFonts")
        rPr.insert(0, rFonts)
    rFonts.set(qn("w:ascii"), name)
    rFonts.set(qn("w:hAnsi"), name)
    rFonts.set(qn("w:cs"), name)
    rFonts.set(qn("w:eastAsia"), name)


def add_formatted_runs(p, text, size_pt=12, base_bold=False):
    """Supports *italic* inline segments cleanly without clashing with UML '1..*'."""
    clean = text.replace("`", "").replace("1..*", "1..\uE000")
    parts = re.split(r"(\*[^*]+\*)", clean)
    for part in parts:
        if not part:
            continue
        if part.startswith("*") and part.endswith("*") and len(part) > 2:
            r = p.add_run(part[1:-1].replace("\uE000", "*"))
            set_cell_run_font(r, size_pt=size_pt, bold=base_bold, italic=True)
        else:
            r = p.add_run(part.replace("\uE000", "*"))
            set_cell_run_font(r, size_pt=size_pt, bold=base_bold, italic=False)


def add_body_p(doc, text, justify=True, spacing=2.0, space_after=0, space_before=0,
               left_cm=0.0, first_line_cm=0.0, bold=False, keep_with_next=False, size_pt=12):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY if justify else WD_ALIGN_PARAGRAPH.LEFT
    pf = p.paragraph_format
    pf.line_spacing = spacing
    pf.space_before = Pt(space_before)
    pf.space_after = Pt(space_after)
    if left_cm:
        pf.left_indent = Cm(left_cm)
    if first_line_cm:
        pf.first_line_indent = Cm(first_line_cm)
    pf.keep_with_next = keep_with_next
    add_formatted_runs(p, text, size_pt=size_pt, base_bold=bold)
    return p


def add_centered_heading(doc, text, size_pt=14, keep_with_next=True):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    pf = p.paragraph_format
    pf.line_spacing = 1.5
    pf.space_before = Pt(0)
    pf.space_after = Pt(0)
    pf.keep_with_next = keep_with_next
    add_formatted_runs(p, text, size_pt=size_pt, base_bold=True)
    return p


def add_list_item(doc, label, text, left_cm=0.75, hanging_cm=0.65, bold_all=False,
                  bold_label=True, spacing=2.0, keep_with_next=False, size_pt=12, space_after=0,
                  page_break_before=False):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT if bold_all else WD_ALIGN_PARAGRAPH.JUSTIFY
    pf = p.paragraph_format
    pf.line_spacing = spacing
    pf.space_before = Pt(0)
    pf.space_after = Pt(space_after)
    pf.left_indent = Cm(left_cm)
    pf.first_line_indent = Cm(-hanging_cm)
    pf.keep_with_next = keep_with_next
    pf.page_break_before = page_break_before
    rl = p.add_run(label + " ")
    set_cell_run_font(rl, size_pt=size_pt, bold=(bold_label or bold_all))
    add_formatted_runs(p, text, size_pt=size_pt, base_bold=bold_all)
    return p


def add_page_number_footer(section):
    footer = section.footer
    footer.is_linked_to_previous = False
    p = footer.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    # Remove any existing runs
    for child in list(p._element):
        if child.tag != qn("w:pPr"):
            p._element.remove(child)
    r1 = p.add_run()
    set_cell_run_font(r1, size_pt=12)
    r1._element.append(parse_xml(f'<w:fldChar {nsdecls("w")} w:fldCharType="begin"/>'))
    r2 = p.add_run()
    set_cell_run_font(r2, size_pt=12)
    r2._element.append(parse_xml(f'<w:instrText {nsdecls("w")} xml:space="preserve"> PAGE </w:instrText>'))
    r3 = p.add_run()
    set_cell_run_font(r3, size_pt=12)
    r3._element.append(parse_xml(f'<w:fldChar {nsdecls("w")} w:fldCharType="separate"/>'))
    r4 = p.add_run("1")
    set_cell_run_font(r4, size_pt=12)
    r5 = p.add_run()
    set_cell_run_font(r5, size_pt=12)
    r5._element.append(parse_xml(f'<w:fldChar {nsdecls("w")} w:fldCharType="end"/>'))


def setup_portrait_section(section, is_first=False):
    section.orientation = WD_ORIENT.PORTRAIT
    section.page_width = Cm(21.0)
    section.page_height = Cm(29.7)
    section.left_margin = Cm(4.0)
    section.top_margin = Cm(4.0)
    section.right_margin = Cm(3.0)
    section.bottom_margin = Cm(3.0)
    section.header_distance = Cm(1.25)
    section.footer_distance = Cm(1.25)
    section.different_first_page_header_footer = is_first
    add_page_number_footer(section)


def switch_to_landscape(doc):
    sec = doc.add_section(WD_SECTION.NEW_PAGE)
    sec.orientation = WD_ORIENT.LANDSCAPE
    sec.page_width = Cm(29.7)
    sec.page_height = Cm(21.0)
    # Sisi jilid di atas 4 cm, sisi lain 3 cm
    sec.top_margin = Cm(4.0)
    sec.left_margin = Cm(3.0)
    sec.right_margin = Cm(3.0)
    sec.bottom_margin = Cm(3.0)
    sec.header_distance = Cm(1.25)
    sec.footer_distance = Cm(1.25)
    sec.different_first_page_header_footer = False
    add_page_number_footer(sec)
    return sec


def switch_to_portrait(doc):
    sec = doc.add_section(WD_SECTION.NEW_PAGE)
    setup_portrait_section(sec, is_first=False)
    return sec


# ---------------------------------------------------------------------------
# Figure Tracker & Readability Calculator
# ---------------------------------------------------------------------------
class FigureManager:
    def __init__(self):
        self.count = 0
        self.rows = []

    def add_figure(self, doc, img_path, title, orientation, max_w_cm, max_h_cm, min_src_px, min_req_pt,
                   logical_h_ref=None, compact=False, page_break_before=False):
        """
        Adds centered figure + centered single-spaced caption + records cek_gambar.csv metrics.
        Keep-with-next links image -> Gambar 4. N -> Sumber : Dokumen Penulis.
        """
        self.count += 1
        fig_no = f"4.{self.count}"
        pw, ph = get_png_size(img_path)

        ratio = pw / ph
        if (max_w_cm / max_h_cm) >= ratio:
            print_h = max_h_cm
            print_w = print_h * ratio
        else:
            print_w = max_w_cm
            print_h = print_w / ratio

        dpi_eff = pw / (print_w / 2.54)

        if logical_h_ref is not None:
            smallest_pt = min_src_px * (print_h * 28.3464567 / logical_h_ref)
        else:
            smallest_pt = min_src_px * (print_w * 28.3464567 / pw)

        status = "LULUS" if smallest_pt >= min_req_pt else "GAGAL"

        p_img = doc.add_paragraph()
        p_img.alignment = WD_ALIGN_PARAGRAPH.CENTER
        pf = p_img.paragraph_format
        pf.line_spacing = 1.0
        pf.space_before = Pt(0 if compact else 4)
        pf.space_after = Pt(0 if compact else 2)
        pf.keep_with_next = True
        pf.keep_together = True
        pf.page_break_before = page_break_before
        run_img = p_img.add_run()
        run_img.add_picture(img_path, width=Cm(print_w), height=Cm(print_h))

        p_cap = doc.add_paragraph()
        p_cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        pf2 = p_cap.paragraph_format
        pf2.line_spacing = 1.0
        pf2.space_before = Pt(0)
        pf2.space_after = Pt(0)
        pf2.keep_with_next = True
        add_formatted_runs(p_cap, f"Gambar 4. {self.count} {title}", size_pt=10.5 if compact else 11, base_bold=True)

        p_src = doc.add_paragraph()
        p_src.alignment = WD_ALIGN_PARAGRAPH.CENTER
        pf3 = p_src.paragraph_format
        pf3.line_spacing = 1.0
        pf3.space_before = Pt(0)
        pf3.space_after = Pt(0 if compact else 6)
        r_src = p_src.add_run("Sumber : Dokumen Penulis")
        set_cell_run_font(r_src, size_pt=10.5 if compact else 11, bold=False)

        self.rows.append([
            fig_no,
            os.path.basename(img_path),
            f"{pw}x{ph}",
            f"{print_w:.2f} x {print_h:.2f}",
            f"{dpi_eff:.1f}",
            f"{smallest_pt:.2f}",
            orientation,
            status,
        ])
        return self.count


# ---------------------------------------------------------------------------
# Build Document Content
# ---------------------------------------------------------------------------
def build():
    doc = docx.Document()
    setup_portrait_section(doc.sections[0], is_first=True)

    normal = doc.styles["Normal"]
    normal.font.name = "Times New Roman"
    normal.font.size = Pt(12)

    fm = FigureManager()

    # Title (no intro paragraph before A)
    add_centered_heading(doc, "BAB IV", size_pt=14, keep_with_next=True)
    add_centered_heading(doc, "PEMBAHASAN", size_pt=14, keep_with_next=True)
    p_spacer = doc.add_paragraph()
    p_spacer.paragraph_format.space_before = Pt(0)
    p_spacer.paragraph_format.space_after = Pt(6)

    # =========================================================================
    # A. Proses Bisnis
    # =========================================================================
    add_list_item(doc, "A.", "Proses Bisnis", left_cm=0.75, hanging_cm=0.75, bold_all=True,
                  spacing=1.5, keep_with_next=True, space_after=4)

    add_body_p(
        doc,
        "Sistem Audit Persediaan PT Hiro Group Indonesia merupakan aplikasi desktop berbasis Java Swing "
        "yang dikembangkan pada lingkungan NetBeans dan terhubung ke basis data MySQL (audit_db) "
        "untuk menggantikan rekapitulasi manual persediaan lintas cabang restoran. Tujuan utama sistem "
        "ini adalah menjaga akurasi catatan stok bahan baku, mempercepat proses audit bulanan di setiap "
        "*outlet*, mengendalikan susut bahan baku (*waste*) pada resep menu, serta menyajikan laporan "
        "operasional resmi yang siap dicetak beserta rincian grafik.",
        first_line_cm=1.0
    )

    add_body_p(
        doc,
        "Pengguna aplikasi terbagi menjadi tiga peran (*role*) dengan hak akses yang terpisah, yaitu "
        "*Superadmin*, Auditor, dan *Staff Outlet*. *Superadmin* memiliki otoritas penuh atas seluruh "
        "modul mulai dari pemantauan *Dashboard*, pengelolaan tujuh menu *Master* Data (termasuk Manajemen *User* "
        "dan Manajemen *Role*), pengelolaan transaksi stok, pelaksanaan audit bulanan, hingga pencetakan "
        "laporan resmi. Auditor memiliki akses operasional penuh pada *Dashboard*, lima data master inti "
        "(*Master Item*, Kategori Item, Kelas Item, *Outlet*, dan Satuan (UOM)), seluruh modul transaksi, "
        "audit bulanan, dan pelaporan, namun tidak dapat mengakses pengelolaan akun maupun peran pengguna. "
        "Sementara itu, *Staff Outlet* dibatasi hanya dapat mengakses menu *Stock on Hand* khusus cabang "
        "tempat akun tersebut ditugaskan.",
        first_line_cm=1.0
    )

    add_body_p(doc, "Adapun alur proses bisnis utama yang dijalankan di dalam sistem meliputi:", space_after=0)

    proses_utama = [
        "Autentikasi pengguna dengan verifikasi *hash* kata sandi BCrypt dan pemetaan menu sesuai *role*.",
        "Pengelolaan data master pendukung (Kategori Item, Kelas Item, *Outlet*, Satuan (UOM), Manajemen *User*, dan Manajemen *Role*) serta pendaftaran *Master Item* yang dapat dialokasikan ke banyak *outlet* sekaligus menggunakan format *array* JSON.",
        "Pencatatan transaksi penerimaan barang dari vendor (*Receiving*) serta penjualan menu harian (*Sales*), baik melalui input formulir maupun impor massal berkas Excel (Apache POI).",
        "Pengelolaan mutasi perpindahan stok (*Transfer In* dan *Transfer Out*) pada modul *Stock on Hand* secara tersaring sesuai daftar *outlet* milik item atau *outlet* asal *Staff Outlet*.",
        "Pendefinisian komposisi bahan baku menu pada modul *Recipe* sekaligus perhitungan persentase *waste* serta konversi pemakaian bahan berdasarkan kuantitas penjualan (*Sales*).",
        "Pelaksanaan proses audit bulanan untuk merekonsiliasi saldo awal, penerimaan, penjualan berbasis resep, pemakaian manual, dan *waste* terhadap stok fisik aktual di gudang *outlet*.",
        "Pemantauan indikator kinerja pada *Dashboard* serta pratinjau grafik XChart dan pencetakan lima laporan resmi ber-kop perusahaan melalui JasperViewer serta ekspor PDF maupun Excel.",
    ]
    for idx, item in enumerate(proses_utama, start=1):
        add_list_item(doc, f"{idx}.", item, left_cm=1.5, hanging_cm=0.65, bold_label=False)

    # =========================================================================
    # B. Aturan Bisnis
    # =========================================================================
    add_list_item(doc, "B.", "Aturan Bisnis", left_cm=0.75, hanging_cm=0.75, bold_all=True,
                  spacing=1.5, keep_with_next=True, space_after=4)

    add_body_p(
        doc,
        "Setiap operasi di dalam aplikasi tunduk pada aturan validasi integritas data dan otorisasi berbasis peran. "
        "Pada saat masuk sistem, hanya akun berstatus *Active* yang diizinkan membuka jendela utama aplikasi, "
        "sedangkan status aktif akun terus dipantau secara berkala selama sesi berjalan. Untuk menjaga pemisahan "
        "wewenang, akun *Staff Outlet* wajib terikat pada satu cabang tertentu dan sistem menyembunyikan pilihan "
        "*outlet* lain agar pencatatan mutasi *Transfer In* maupun *Transfer Out* hanya menyentuh stok cabang "
        "tersebut. Pengurangan stok pada transaksi *Transfer Out* juga ditolak apabila stok saat ini bernilai nol "
        "atau melebihi ketersediaan stok aktual pada tabel saldo gudang.",
        first_line_cm=1.0
    )

    add_body_p(
        doc,
        "Pada pengolahan data induk barang, nomor item bersifat unik dan tidak boleh diduplikasi, namun setiap "
        "item dapat dihubungkan ke banyak *outlet* sekaligus melalui daftar pilihan berganda yang disimpan sebagai "
        "struktur JSON. Penambahan atau pengeditan daftar *outlet* pada *Master Item* secara otomatis menyinkronkan "
        "tabel stok berjalan, yakni membuat catatan stok awal bernilai nol untuk *outlet* yang baru dipilih serta "
        "menghapus catatan stok *outlet* yang dibatalkan pilihannya setelah pengguna menyetujui konfirmasi dampak. "
        "Sebaliknya, penghapusan *Master Item* dilindungi dengan peringatan keterkaitan terhadap transaksi stok, "
        "resep, penerimaan, penjualan, dan riwayat audit yang terhubung.",
        first_line_cm=1.0
    )

    add_body_p(
        doc,
        "Pada perhitungan bahan baku dan rekonsiliasi audit bulanan, persentase susut bahan (*waste*) dihitung "
        "secara otomatis dari selisih berat awal terhadap berat akhir dibagi berat awal lalu dikalikan seratus "
        "persen, sedangkan total pemakaian bahan berdasarkan penjualan diperoleh dari perkalian jumlah menu terjual "
        "dengan berat awal bahan pada resep terkait. Ketika auditor melakukan pencatatan audit untuk kombinasi "
        "*outlet*, item, dan periode bulan tertentu, sistem menarik saldo akhir bulan sebelumnya secara otomatis, "
        "menjumlahkan penerimaan barang serta kebutuhan resep, lalu menghitung stok sistem (SOH Sistem) dari hasil "
        "penjumlahan saldo akhir dan penerimaan dikurangi penjumlahan penjualan, pemakaian manual, dan *waste* manual. "
        "Nilai stok sistem tersebut selanjutnya dibandingkan dengan kuantitas fisik *Stock on Hand* untuk memperoleh "
        "selisih akhir (*variance*), sementara proses pencetakan laporan resmi mewajibkan pengisian nama serta "
        "jabatan penyetak untuk dicantumkan pada bagian pengesahan dokumen.",
        first_line_cm=1.0
    )

    # =========================================================================
    # C. Dekomposisi Fungsi (Halaman A4 normal Portrait seperti halaman lainnya)
    # =========================================================================
    add_list_item(doc, "C.", "Dekomposisi Fungsi", left_cm=0.75, hanging_cm=0.75, bold_all=True,
                  spacing=1.5, keep_with_next=True, space_after=4, page_break_before=True)
    fm.add_figure(
        doc,
        "laporan_bab4/diagrams/dekomposisi_fungsi.png",
        "Diagram Dekomposisi Fungsi Sistem Audit Persediaan Hiro Group",
        "Portrait", 14.0, 17.5, 36.0, 8.0
    )

    # =========================================================================
    # D. Pemodelan Perangkat Lunak
    # =========================================================================
    add_list_item(doc, "D.", "Pemodelan Perangkat Lunak", left_cm=0.75, hanging_cm=0.75, bold_all=True,
                  spacing=1.5, keep_with_next=True, space_after=2)

    add_list_item(doc, "1.", "*Unified Modeling Language* (UML)", left_cm=1.4, hanging_cm=0.65,
                  bold_all=True, spacing=1.5, keep_with_next=True, space_after=2)

    add_body_p(
        doc,
        "Menurut Rosa A.S. dan M. Shalahuddin (2018), *Unified Modeling Language* (UML) adalah bahasa "
        "pemodelan standar yang digunakan untuk mendefinisikan kebutuhan, membuat analisis dan desain, serta "
        "menggambarkan arsitektur sistem pada pemrograman berorientasi objek (Fowler, 2003). Spesifikasi "
        "resmi UML versi 2.5.1 menyediakan notasi diagram struktural dan perilaku guna memetakan aktor, alur "
        "aktivitas, interaksi antarobjek, hingga rancangan kelas perangkat lunak secara sistematis (OMG, 2017).",
        left_cm=1.4, first_line_cm=0.8
    )

    # a. Use Case Diagram
    add_list_item(doc, "a.", "*Use Case* Diagram", left_cm=2.0, hanging_cm=0.6,
                  bold_all=True, spacing=1.5, keep_with_next=True, space_after=2)
    p_uc_intro = add_body_p(
        doc,
        "Menurut Rosa A.S. dan M. Shalahuddin (2018:155), *use case* atau diagram *use case* merupakan "
        "pemodelan untuk kelakuan (*behavior*) sistem informasi yang akan dibuat dan digunakan untuk mengetahui "
        "fungsi apa saja yang ada di dalam sebuah sistem informasi serta siapa saja yang berhak menggunakan "
        "fungsi-fungsi tersebut. Pada Sistem Audit Persediaan Hiro Group terdapat tiga aktor utama, yaitu "
        "*Superadmin*, Auditor, dan *Staff Outlet*.",
        left_cm=2.0, first_line_cm=0.8
    )
    fm.add_figure(
        doc,
        "laporan_bab4/diagrams/use_case.png",
        "*Use Case* Diagram Sistem Audit Persediaan Hiro Group",
        "Portrait", 14.0, 18.8, 36.0, 8.0
    )

    # b. Activity Diagram
    add_list_item(doc, "b.", "*Activity* Diagram", left_cm=2.0, hanging_cm=0.6,
                  bold_all=True, spacing=1.5, keep_with_next=True, space_after=2)
    add_body_p(
        doc,
        "Menurut Rosa A.S. dan M. Shalahuddin (2018:161), *activity* diagram atau diagram aktivitas "
        "menggambarkan *workflow* (aliran kerja) atau aktivitas dari sebuah sistem atau proses bisnis maupun "
        "menu yang ada pada perangkat lunak. Berikut merupakan rancangan *activity* diagram untuk seluruh "
        "15 menu dan proses utama sistem dengan pembagian *swimlane* Aktor dan Sistem:",
        left_cm=2.0, first_line_cm=0.8
    )

    menus_15 = [
        ("*Login* (Masuk)", "act_01_login.png", "seq_01_login.png", "*Activity* Diagram Proses Masuk (*Login*)", "*Sequence* Diagram Proses Masuk (*Login*)"),
        ("*Dashboard*", "act_02_dashboard.png", "seq_02_dashboard.png", "*Activity* Diagram Menu *Dashboard*", "*Sequence* Diagram Menu *Dashboard*"),
        ("*Master Item*", "act_03_master_item.png", "seq_03_master_item.png", "*Activity* Diagram Menu *Master Item*", "*Sequence* Diagram Menu *Master Item*"),
        ("Kategori Item", "act_04_kategori_item.png", "seq_04_kategori_item.png", "*Activity* Diagram Menu Kategori Item", "*Sequence* Diagram Menu Kategori Item"),
        ("Kelas Item", "act_05_kelas_item.png", "seq_05_kelas_item.png", "*Activity* Diagram Menu Kelas Item", "*Sequence* Diagram Menu Kelas Item"),
        ("*Outlet*", "act_06_outlet.png", "seq_06_outlet.png", "*Activity* Diagram Menu *Outlet*", "*Sequence* Diagram Menu *Outlet*"),
        ("Satuan (UOM)", "act_07_uom.png", "seq_07_uom.png", "*Activity* Diagram Menu Satuan (UOM)", "*Sequence* Diagram Menu Satuan (UOM)"),
        ("Manajemen *User*", "act_08_manajemen_user.png", "seq_08_manajemen_user.png", "*Activity* Diagram Menu Manajemen *User*", "*Sequence* Diagram Menu Manajemen *User*"),
        ("Manajemen *Role*", "act_09_manajemen_role.png", "seq_09_manajemen_role.png", "*Activity* Diagram Menu Manajemen *Role*", "*Sequence* Diagram Menu Manajemen *Role*"),
        ("*Receiving*", "act_10_receiving.png", "seq_10_receiving.png", "*Activity* Diagram Menu *Receiving*", "*Sequence* Diagram Menu *Receiving*"),
        ("*Stock on Hand*", "act_11_soh.png", "seq_11_soh.png", "*Activity* Diagram Menu *Stock on Hand*", "*Sequence* Diagram Menu *Stock on Hand*"),
        ("*Recipe*", "act_12_recipe.png", "seq_12_recipe.png", "*Activity* Diagram Menu *Recipe*", "*Sequence* Diagram Menu *Recipe*"),
        ("*Sales*", "act_13_sales.png", "seq_13_sales.png", "*Activity* Diagram Menu *Sales*", "*Sequence* Diagram Menu *Sales*"),
        ("Audit", "act_14_audit.png", "seq_14_audit.png", "*Activity* Diagram Menu Audit", "*Sequence* Diagram Menu Audit"),
        ("Laporan & Cetak Laporan", "act_15_cetak_laporan.png", "seq_15_cetak_laporan.png", "*Activity* Diagram Menu Laporan & Cetak Laporan", "*Sequence* Diagram Menu Laporan & Cetak Laporan"),
    ]

    for idx, (m_title, act_file, _seq_file, act_cap, _seq_cap) in enumerate(menus_15, start=1):
        add_list_item(doc, f"{idx})", m_title, left_cm=2.6, hanging_cm=0.6,
                      bold_all=True, spacing=1.5, keep_with_next=True, space_after=2)
        fm.add_figure(
            doc,
            f"laporan_bab4/diagrams/{act_file}",
            act_cap,
            "Portrait", 14.0, 18.2, 36.0, 8.0
        )

    # c. Sequence Diagram (exact same list & order as Activity)
    add_list_item(doc, "c.", "*Sequence* Diagram", left_cm=2.0, hanging_cm=0.6,
                  bold_all=True, spacing=1.5, keep_with_next=True, space_after=2)
    add_body_p(
        doc,
        "Menurut Rosa A.S. dan M. Shalahuddin (2018:165), *sequence* diagram menggambarkan kelakuan objek "
        "pada *use case* dengan mendeskripsikan waktu hidup objek (*lifeline*) dan pesan (*message*) yang "
        "dikirimkan serta diterima antarobjek terhadap urutan waktu (Fowler, 2003:53). Berikut adalah "
        "15 *sequence* diagram dengan urutan menu yang identik dengan *activity* diagram:",
        left_cm=2.0, first_line_cm=0.8
    )

    for idx, (m_title, _act_file, seq_file, _act_cap, seq_cap) in enumerate(menus_15, start=1):
        add_list_item(doc, f"{idx})", m_title, left_cm=2.6, hanging_cm=0.6,
                      bold_all=True, spacing=1.5, keep_with_next=True, space_after=2)
        fm.add_figure(
            doc,
            f"laporan_bab4/diagrams/{seq_file}",
            seq_cap,
            "Portrait", 14.0, 18.2, 36.0, 8.0
        )

    # d. Class Diagram
    add_list_item(doc, "d.", "*Class* Diagram", left_cm=2.0, hanging_cm=0.6,
                  bold_all=True, spacing=1.5, keep_with_next=True, space_after=2)
    add_body_p(
        doc,
        "Menurut Rosa A.S. dan M. Shalahuddin (2018:141), *class* diagram atau diagram kelas menggambarkan "
        "struktur sistem dari segi pendefinisian kelas-kelas yang akan dibuat untuk membangun sistem beserta "
        "atribut dan metode atau operasinya (Fowler, 2003:35). Agar ukuran teks pada cetakan tetap terbaca "
        "minimal 8 pt, diagram kelas Sistem Audit Persediaan disajikan dalam tiga gambar terkelompok yang "
        "tetap mempertahankan keterhubungan relasi antarkelasnya.",
        left_cm=2.0, first_line_cm=0.8
    )

    fm.add_figure(doc, "laporan_bab4/diagrams/class_01_master.png",
                  "*Class* Diagram Kelompok Autentikasi & Master Data",
                  "Portrait", 14.0, 18.5, 36.0, 8.0)
    fm.add_figure(doc, "laporan_bab4/diagrams/class_02_transaksi.png",
                  "*Class* Diagram Kelompok Transaksi Operasional & Audit",
                  "Portrait", 14.0, 18.5, 36.0, 8.0)
    fm.add_figure(doc, "laporan_bab4/diagrams/class_03_laporan.png",
                  "*Class* Diagram Kelompok *Dashboard*, Laporan, & Utilitas",
                  "Portrait", 14.0, 18.5, 36.0, 8.0)

    add_body_p(doc, "Penjelasan :", left_cm=2.0, bold=True, keep_with_next=True, space_before=6, space_after=2)

    class_specs = [
        ("User (model.User)",
         "userId : int, username : String, password : String, fullName : String, roleId : int, roleName : String, outletId : Integer, outletName : String, status : String.",
         "getUserId(), setUserId(), getUsername(), setUsername(), getRoleId(), setRoleId(), getOutletId(), setOutletId(), getStatus(), setStatus().",
         "*Association* 1..* dengan Role karena setiap pengguna wajib memiliki satu peran otorisasi, serta *association* 0..1 dengan Outlet khusus peran *Staff Outlet* untuk membatasi cabang akses stok.",
         "Merepresentasikan entitas akun pengguna aplikasi beserta informasi peran dan status aktifnya."),
        ("Role (model.Role)",
         "roleId : int, roleName : String.",
         "getRoleId(), setRoleId(), getRoleName(), setRoleName(), toString().",
         "*Association* 1 ke 1..* terhadap User sebagai induk referensi penentu daftar hak akses modul.",
         "Menyimpan data peran hak akses pengguna (*Superadmin*, Auditor, *Staff Outlet*)."),
        ("Outlet (model.Outlet)",
         "outletId : int, outletName : String, createdAt : Timestamp, updatedAt : Timestamp.",
         "getOutletId(), setOutletId(), getOutletName(), setOutletName(), getCreatedAt(), getUpdatedAt().",
         "*Association* 1..* berbasis JSON dengan MasterItem karena satu item dapat dialokasikan ke banyak cabang sekaligus, serta berelasi dengan User, StockOnHand, Sales, dan AuditVisit.",
         "Merepresentasikan cabang restoran milik PT Hiro Group Indonesia sebagai lokasi penyimpanan stok."),
        ("ItemCategory (model.ItemCategory)",
         "itemCategoryId : int, itemCategoryName : String, createdAt : Timestamp, updatedAt : Timestamp.",
         "getItemCategoryId(), setItemCategoryId(), getItemCategoryName(), setItemCategoryName().",
         "*Association* 1..* terhadap MasterItem agar setiap barang memiliki kategori pengelompokan yang seragam.",
         "Menyimpan daftar kategori pengelompokan barang pada modul data master."),
        ("ItemClass (model.ItemClass)",
         "itemClassId : int, itemClassName : String, createdAt : Timestamp, updatedAt : Timestamp.",
         "getItemClassId(), setItemClassId(), getItemClassName(), setItemClassName().",
         "*Association* 1..* terhadap MasterItem untuk mengelompokkan kelas klasifikasi bahan maupun aset.",
         "Merepresentasikan master kelas barang dalam sistem persediaan."),
        ("Uom (model.Uom)",
         "uomId : int, uomName : String, createdAt : Timestamp, updatedAt : Timestamp.",
         "getUomId(), setUomId(), getUomName(), setUomName().",
         "*Association* 1..* terhadap MasterItem (satuan dasar dan pembelian) serta Recipe untuk konsistensi konversi berat dan unit stok.",
         "Menyimpan referensi satuan ukur barang (*Unit of Measurement*)."),
        ("MasterItem (model.MasterItem)",
         "itemId : int, itemNumber : String, itemDesc : String, itemClassId : int, baseUomId : int, purchUomId : int, standartCost : BigDecimal, currentCost : BigDecimal, qtyPurchUom : int, priceList : BigDecimal, itemCategoryId : int, outletIds : List<Integer>, outletName : String.",
         "getItemId(), getItemNumber(), setItemNumber(), getOutletIds(), setOutletIds(), getCurrentCost(), beserta seluruh *getter* dan *setter* lainnya.",
         "*Association* terhadap ItemCategory, ItemClass, Uom, dan relasi jamak *Outlet* (outletIds), serta diacu oleh entitas StockOnHand, Receiving, Recipe, dan AuditVisit.",
         "Menampung definisi induk barang unik beserta daftar *outlet* pemilik yang disimpan dalam kolom JSON master_item.outlet_id."),
        ("MasterItemDAO (dao.MasterItemDAO)",
         "Konstanta *query* SQL BASE_SELECT dan daftar utilitas internal pemetaan JSON *outlet*.",
         "findPage(), count(), insert(), update(), delete(), findByItemNumber().",
         "*Dependency* terhadap MasterItem dan DBConnection untuk mengeksekusi transaksi SQL pada master_item sekaligus penyinkronan otomatis baris soh.",
         "Mengelola operasi CRUD *Master Item*, membuat stok awal bernilai 0 saat *outlet* baru dipilih, serta menghapus stok *outlet* yang dibatalkan centangnya."),
        ("UserDAO (dao.UserDAO)",
         "Memanfaatkan koneksi langsung melalui kelas utilitas DBConnection.",
         "login(), findPage(), count(), insert(), update(), delete(), isActive().",
         "*Dependency* terhadap User dan DBConnection karena mengonversi hasil *query* autentikasi dan *hash* BCrypt menjadi objek User.",
         "Menangani proses *login*, validasi status aktif pengguna, dan pengelolaan tabel users."),
        ("Receiving (model.Receiving)",
         "receivingId : int, popReceiptNumber : String, popType : String, receiptDate : Date, poNumber : String, itemNumber : String, itemDescription : String, qtyShipped : BigDecimal, qtyInvoiced : BigDecimal, uOfM : String, unitCost : BigDecimal, extendedCost : BigDecimal, vendorId : String, vendorName : String, outlet : String, qtyReturn : BigDecimal.",
         "getReceivingId(), getItemNumber(), getQtyShipped(), getExtendedCost(), getOutlet(), beserta *getter* dan *setter* terkait.",
         "*Association* dengan MasterItem (berdasarkan itemNumber) dan Outlet karena mencatat penerimaan barang ke masing-masing cabang.",
         "Merepresentasikan data transaksi penerimaan barang (*Receiving*) yang masuk dari vendor."),
        ("StockOnHand (model.StockOnHand)",
         "sohId : int, itemId : int, outletId : int, itemNumber : String, itemDesc : String, outletName : String, qty : BigDecimal, dateSoh : Date.",
         "getSohId(), getItemId(), getOutletId(), getQty(), setQty(), getDateSoh().",
         "*Association* komposit antara MasterItem dan Outlet sehingga setiap pasangan item dan cabang memiliki satu catatan stok aktif.",
         "Menyimpan kuantitas persediaan berjalan (*Stock on Hand*) per item pada masing-masing *outlet*."),
        ("Recipe (model.Recipe)",
         "resepId : int, itemResepCode : String, resepDesc : String, itemId : int, itemNumber : String, initialWeight : BigDecimal, finalWeight : BigDecimal, waste : BigDecimal, uomId : int, qtySold : BigDecimal, extQty : BigDecimal.",
         "getResepId(), getItemResepCode(), getInitialWeight(), getFinalWeight(), getWaste(), getExtQty().",
         "*Association* dengan MasterItem (bahan baku penyusun), Uom, serta Sales (itemResepCode memetakan kode menu terjual).",
         "Memodelkan rincian bahan baku resep menu beserta perhitungan persentase susut (*waste*) dan kebutuhan total bahan."),
        ("Sales (model.Sales)",
         "salesId : int, noInvoice : String, itemNumber : String, itemDescription : String, quantity : int, unitPrice : BigDecimal, extendedPrice : BigDecimal, tanggal : Date, outletId : Integer.",
         "getSalesId(), getNoInvoice(), getItemNumber(), getQuantity(), getExtendedPrice(), getOutletId().",
         "*Association* dengan Outlet (outletId) serta terhubung secara logis ke Recipe melalui itemNumber kode menu penjualan.",
         "Merepresentasikan transaksi penjualan menu harian di setiap *outlet* beserta perhitungan nilai jualnya."),
        ("AuditVisit (model.AuditVisit)",
         "auditId : int, outletId : int, itemNumber : String, periodeBulan : Date, endBalance : BigDecimal, receiving : BigDecimal, sales : BigDecimal, qtyPemakaian : BigDecimal, qtyWaste : BigDecimal, sohSystem : BigDecimal, auditQty : BigDecimal.",
         "getAuditId(), getEndBalance(), getReceiving(), getSales(), getSohSystem(), getAuditQty().",
         "*Association* terhadap Outlet, MasterItem, Receiving, Recipe/Sales, dan StockOnHand untuk mengagregasi perhitungan audit bulanan.",
         "Menyimpan rekam jejak hasil audit bulanan tiap bahan per *outlet* termasuk stok sistem dan stok fisik aktual."),
        ("StockOnHandDAO (dao.StockOnHandDAO)",
         "Memanfaatkan transaksi aman melalui DBConnection.",
         "count(), findPage(), findPageForOutlet(), stockIn(), stockOut(), insert(), update(), delete(), findCurrentQty().",
         "*Dependency* terhadap StockOnHand dan DBConnection dengan penguncian baris (FOR UPDATE) untuk menghindari inkonsistensi saldo saat mutasi.",
         "Menjalankan mutasi penambahan (*Transfer In*) dan pengurangan (*Transfer Out*) stok serta menyaring data khusus *Staff Outlet*."),
        ("AuditDAO (dao.AuditDAO)",
         "Memanfaatkan koneksi basis data melalui DBConnection.",
         "findPreviousMonthAuditQty(), sumReceivingByItemNumber(), sumRecipeExtQtyByItemNumber(), lookupSohQty(), insert(), delete(), findPage().",
         "*Dependency* terhadap AuditVisit dan DBConnection karena membaca agregasi lintas tabel audit_visit, receiving, sales, resep, dan soh.",
         "Menarik komponen perhitungan otomatis audit dan menyimpan catatan audit bulanan ke tabel audit_visit."),
        ("RecipeDAO & SalesDAO (dao.RecipeDAO, dao.SalesDAO)",
         "Menggunakan koneksi SQL dari DBConnection.",
         "findPage(), count(), insert(), update(), delete(), replaceAllFromImport().",
         "*Dependency* terhadap model Recipe, Sales, dan DBConnection untuk proses penyimpanan data tunggal maupun impor massal Excel.",
         "Mengelola persistensi resep bahan baku dan transaksi penjualan termasuk penghapusan maupun pemuatan massal dari Excel."),
        ("MainFrame (view.MainFrame)",
         "cardLayout : CardLayout, contentPanel : JPanel, panels : Map<String, JPanel>, navButtons : Map<String, JButton>, lblUser : JLabel.",
         "showModule(key), registerModules(), applyAuthorization(), updateUserBadge().",
         "*Aggregation* terhadap seluruh panel modul antarmuka (DashboardPanel, ReportsPanel, dan modul transaksi/master) serta *dependency* pada SessionManager.",
         "Berperan sebagai jendela utama aplikasi yang mengatur navigasi *sidebar* dan otorisasi tampilan per peran."),
        ("DashboardPanel (view.DashboardPanel)",
         "dao : DashboardDAO, cbType : JComboBox, kartu KPI, pemilih tanggal, dan tabel ringkasan.",
         "refreshData(), loadTable(), exportPdf().",
         "*Dependency* terhadap DashboardDAO dan PdfExportUtil untuk memuat statistik dan mengekspor laporan PDF.",
         "Menampilkan ringkasan empat kartu KPI utama serta tabel analitik cepat bagi *Superadmin* dan Auditor."),
        ("ReportsPanel (view.ReportsPanel)",
         "dao : ReportDAO, cbType : JComboBox, cbOutlet : JComboBox, kontrol tanggal, grafik XChart, tombol cetak.",
         "refreshData(), loadReport(), openJasperViewer().",
         "*Dependency* terhadap ReportDAO untuk *query* lima modul laporan dan JasperReportService untuk pratinjau cetak.",
         "Menampilkan visualisasi grafik batang dan diagram *pie* (XChart), tabel detail, serta dialog input penyetak laporan resmi."),
        ("DashboardDAO & ReportDAO (dao.DashboardDAO, dao.ReportDAO)",
         "Mengelola *query* analitik berbasis koneksi DBConnection.",
         "loadSummary(), findReportRows(), dan loadReport(reportType, outletId, startDate, endDate).",
         "*Dependency* terhadap DBConnection untuk menjalankan *query* agregasi dan pencarian JSON (JSON_CONTAINS) laporan resep & bahan baku.",
         "Menyediakan data metrik ringkasan, lima jenis laporan terstruktur, dan seri grafik analitik."),
        ("JasperReportService (util.JasperReportService)",
         "CACHE : Map<String, JasperReport> untuk penyimpanan templat .jrxml terkompilasi.",
         "showReport(...), loadLogoImage().",
         "*Dependency* yang dipanggil oleh ReportsPanel dan memanfaatkan pustaka JasperReports beserta aset gambar logo perusahaan.",
         "Memproses kompilasi laporan .jrxml, menyematkan kop surat Hiro Group Indonesia dan kotak tanda tangan, lalu membuka jendela JasperViewer."),
        ("DBConnection (db.DBConnection)",
         "URL : String, USER : String beserta parameter koneksi MySQL.",
         "connect(), inTransaction(...), pesanError(...), polaCari(...).",
         "*Dependency* inti yang menjadi fondasi seluruh kelas DAO dalam aplikasi.",
         "Membuka koneksi JDBC ke MySQL (audit_db), mengelola transaksi (*commit*/*rollback*), dan menerjemahkan pesan *error* basis data."),
    ]

    for idx, (cname, attr, meth, rel, func) in enumerate(class_specs, start=1):
        add_list_item(doc, f"{idx}.", cname, left_cm=2.0, hanging_cm=0.65, bold_all=True,
                      spacing=1.5, keep_with_next=True, space_after=0)
        add_list_item(doc, "a)", f"Atribut : {attr}", left_cm=2.65, hanging_cm=0.55, bold_label=False, spacing=1.5)
        add_list_item(doc, "b)", f"Metode : {meth}", left_cm=2.65, hanging_cm=0.55, bold_label=False, spacing=1.5)
        add_list_item(doc, "c)", f"Relasi : {rel}", left_cm=2.65, hanging_cm=0.55, bold_label=False, spacing=1.5)
        add_list_item(doc, "d)", f"Fungsi : {func}", left_cm=2.65, hanging_cm=0.55, bold_label=False, spacing=1.5, space_after=4)

    # =========================================================================
    # E. Rancangan Layar (16 B&W wireframes, no paragraphs)
    # =========================================================================
    add_list_item(doc, "E.", "Rancangan Layar", left_cm=0.75, hanging_cm=0.75, bold_all=True,
                  spacing=1.5, keep_with_next=True, space_after=4)

    wireframes = [
        ("a.", "Rancangan Layar Masuk (*Login*)", "wf_01_login.png"),
        ("b.", "Rancangan Layar *Dashboard*", "wf_02_dashboard.png"),
        ("c.", "Rancangan Layar *Master Item*", "wf_03_master_item.png"),
        ("d.", "Rancangan Layar Kategori Item", "wf_04_kategori_item.png"),
        ("e.", "Rancangan Layar Kelas Item", "wf_05_kelas_item.png"),
        ("f.", "Rancangan Layar *Outlet*", "wf_06_outlet.png"),
        ("g.", "Rancangan Layar Satuan (UOM)", "wf_07_uom.png"),
        ("h.", "Rancangan Layar Manajemen *User*", "wf_08_manajemen_user.png"),
        ("i.", "Rancangan Layar Manajemen *Role*", "wf_09_manajemen_role.png"),
        ("j.", "Rancangan Layar *Receiving*", "wf_10_receiving.png"),
        ("k.", "Rancangan Layar *Stock on Hand*", "wf_11_soh.png"),
        ("l.", "Rancangan Layar *Recipe*", "wf_12_recipe.png"),
        ("m.", "Rancangan Layar *Sales*", "wf_13_sales.png"),
        ("n.", "Rancangan Layar Audit", "wf_14_audit.png"),
        ("o.", "Rancangan Layar Laporan & Grafik", "wf_15_laporan.png"),
        ("p.", "Rancangan Layar Cetak Laporan (JasperViewer)", "wf_16_cetak_laporan.png"),
    ]
    for lbl, title, wf_file in wireframes:
        add_list_item(doc, lbl, title.replace("Rancangan Layar ", ""), left_cm=1.4, hanging_cm=0.6,
                      bold_all=True, spacing=1.5, keep_with_next=True, space_after=2)
        fm.add_figure(
            doc,
            f"laporan_bab4/wireframes/{wf_file}",
            title,
            "Portrait", 14.0, 18.2, 35.0, 8.0
        )

    # =========================================================================
    # F. Tampilan Layar (Landscape sections, 1 screenshot per page, no paragraphs)
    # =========================================================================
    switch_to_landscape(doc)
    add_list_item(doc, "F.", "Tampilan Layar", left_cm=0.4, hanging_cm=0.55, bold_all=True,
                  spacing=1.15, keep_with_next=True, size_pt=12, space_after=1)

    # Helper to add role section & menu screenshots cleanly one per Landscape page
    first_screen = True

    def add_screen_page(role_heading_info, menu_lbl, menu_title, img_rel_path, cap_title, logical_h, font_px=12.0):
        nonlocal first_screen
        need_break = not first_screen
        first_screen = False

        break_on_role = need_break and (role_heading_info is not None)
        break_on_menu = need_break and (role_heading_info is None) and (menu_lbl is not None)
        break_on_img = need_break and (role_heading_info is None) and (menu_lbl is None)

        if role_heading_info is not None:
            r_num, r_name = role_heading_info
            add_list_item(doc, r_num, r_name, left_cm=0.9, hanging_cm=0.55, bold_all=True,
                          spacing=1.0, keep_with_next=True, size_pt=11, space_after=0,
                          page_break_before=break_on_role)
        if menu_lbl is not None:
            add_list_item(doc, menu_lbl, menu_title, left_cm=1.4, hanging_cm=0.5, bold_all=True,
                          spacing=1.0, keep_with_next=True, size_pt=11, space_after=0,
                          page_break_before=break_on_menu)

        if role_heading_info is not None and logical_h < 540:
            avail_h = 11.40
        elif role_heading_info is not None:
            avail_h = 11.95
        elif menu_lbl is not None:
            avail_h = 12.35
        else:
            avail_h = 12.50

        fm.add_figure(
            doc,
            f"laporan_bab4/screenshot/{img_rel_path}",
            cap_title,
            "Landscape", 23.5, avail_h, font_px, 6.0, logical_h_ref=logical_h,
            compact=True, page_break_before=break_on_img
        )

    def resolve_menu_shots(slug, key, label, title, logical_h):
        single = f"{slug}_{key}.png"
        form_f = f"{slug}_{key}_form.png"
        tbl_f = f"{slug}_{key}_tabel.png"
        shots = []
        if os.path.exists(f"laporan_bab4/screenshot/{single}"):
            shots.append((label, title, single, f"Tampilan Layar {title}", 12.0))
        else:
            if os.path.exists(f"laporan_bab4/screenshot/{form_f}"):
                shots.append((label, f"{title} (Bagian Formulir)", form_f, f"Tampilan Layar {title} (Bagian Atas / Formulir)", 12.0))
            if os.path.exists(f"laporan_bab4/screenshot/{tbl_f}"):
                shots.append((None, None, tbl_f, f"Tampilan Layar {title} (Bagian Tabel)", 12.0))
        return shots

    # 1. Superadmin (logical height: login=521, main=699, jasper=501)
    sa_role = ("1.", "*Superadmin*")
    sa_items = [
        ("a.", "Halaman Masuk (*Login*)", "login.png", "Tampilan Layar Masuk (*Login*)", 521.0, 13.0, sa_role),
    ]
    sa_menus = [
        ("b.", "dashboard", "*Dashboard* *Superadmin*"),
        ("c.", "masterItem", "*Master Item* *Superadmin*"),
        ("d.", "itemCategory", "Kategori Item *Superadmin*"),
        ("e.", "itemClass", "Kelas Item *Superadmin*"),
        ("f.", "outlets", "*Outlet* *Superadmin*"),
        ("g.", "uom", "Satuan (UOM) *Superadmin*"),
        ("h.", "userManagement", "Manajemen *User* *Superadmin*"),
        ("i.", "roleManagement", "Manajemen *Role* *Superadmin*"),
        ("j.", "receiving", "*Receiving* *Superadmin*"),
        ("k.", "soh", "*Stock on Hand* *Superadmin*"),
        ("l.", "recipe", "*Recipe* *Superadmin*"),
        ("m.", "sales", "*Sales* *Superadmin*"),
        ("n.", "audit", "Audit *Superadmin*"),
    ]
    for lbl, title, img_p, cap, lh, fpx, rinfo in sa_items:
        add_screen_page(rinfo, lbl, title, img_p, cap, lh, fpx)
    for lbl, key, title in sa_menus:
        for m_lbl, m_title, s_file, s_cap, fpx in resolve_menu_shots("superadmin", key, lbl, title, 699.0):
            add_screen_page(None, m_lbl, m_title, s_file, s_cap, 699.0, fpx)

    # o. Kelima modul Laporan & Grafik pada ReportsPanel
    five_reports = [
        ("audit", "1. Laporan Hasil Audit", 9.17),
        ("recipe", "2. Laporan *Recipe* & Bahan Baku", 9.75),
        ("receiving", "3. Laporan *Receiving*", 9.75),
        ("soh", "4. Laporan *Stock on Hand*", 10.32),
        ("sales", "5. Laporan *Sales*", 9.75),
    ]
    first_rep = True
    for rkey, rtitle, _jrxml_px in five_reports:
        lbl_top = "o." if first_rep else None
        first_rep = False
        add_screen_page(None, lbl_top, f"Laporan & Grafik *Superadmin* - {rtitle} (Bagian Formulir & Grafik)",
                        f"superadmin_reports_{rkey}_form.png",
                        f"Tampilan Layar {rtitle} (Filter & Grafik XChart)", 699.0, 12.0)
        add_screen_page(None, None, None,
                        f"superadmin_reports_{rkey}_tabel.png",
                        f"Tampilan Layar {rtitle} (Bagian Tabel)", 699.0, 12.0)

    # p. Hasil Cetak Resmi (JasperViewer) untuk ke-5 jenis laporan
    first_cetak = True
    for rkey, rtitle, jrxml_px in five_reports:
        lbl_cetak = "p." if first_cetak else None
        first_cetak = False
        add_screen_page(None, lbl_cetak, f"Cetak Laporan Resmi (JasperViewer) - {rtitle} (Bagian Atas / Kop & Tabel)",
                        f"superadmin_cetak_{rkey}_atas.png",
                        f"Tampilan Layar Cetak {rtitle} (Bagian Atas / Kop & Tabel)", 501.0, jrxml_px)
        add_screen_page(None, None, None,
                        f"superadmin_cetak_{rkey}_bawah.png",
                        f"Tampilan Layar Cetak {rtitle} (Halaman Terakhir & Pengesahan)", 501.0, jrxml_px)

    # 2. Auditor (logical height = 649.0; kata "Auditor" baku KBBI sehingga tidak dimiringkan)
    au_role = ("2.", "Auditor")
    au_menus = [
        ("a.", "dashboard", "*Dashboard* Auditor"),
        ("b.", "masterItem", "*Master Item* Auditor"),
        ("c.", "itemCategory", "Kategori Item Auditor"),
        ("d.", "itemClass", "Kelas Item Auditor"),
        ("e.", "outlets", "*Outlet* Auditor"),
        ("f.", "uom", "Satuan (UOM) Auditor"),
        ("g.", "receiving", "*Receiving* Auditor"),
        ("h.", "soh", "*Stock on Hand* Auditor"),
        ("i.", "recipe", "*Recipe* Auditor"),
        ("j.", "sales", "*Sales* Auditor"),
        ("k.", "audit", "Audit Auditor"),
        ("l.", "reports", "Laporan & Grafik Auditor"),
    ]
    first_au = True
    for lbl, key, title in au_menus:
        for m_lbl, m_title, s_file, s_cap, fpx in resolve_menu_shots("auditor", key, lbl, title, 649.0):
            add_screen_page(au_role if first_au else None, m_lbl, m_title, s_file, s_cap, 649.0, fpx)
            first_au = False

    # 3. Staff Outlet (logical height = 561.0)
    so_role = ("3.", "*Staff Outlet*")
    first_so = True
    for m_lbl, m_title, s_file, s_cap, fpx in resolve_menu_shots("staff_outlet", "soh", "a.", "*Stock on Hand* *Staff Outlet*", 561.0):
        add_screen_page(so_role if first_so else None, m_lbl, m_title, s_file, s_cap, 561.0, fpx)
        first_so = False

    out_docx = "laporan_bab4/Bab_4_Pembahasan_Rev3.docx"
    doc.save(out_docx)
    print(f"DOCX SAVED: {out_docx} (Total Figures: {fm.count})")

    out_csv = "laporan_bab4/cek_gambar.csv"
    with open(out_csv, "w", newline="", encoding="utf-8") as cf:
        w = csv.writer(cf)
        w.writerow([
            "No Gambar", "Nama File", "Ukuran Pixel", "Ukuran Cetak (cm)",
            "DPI Efektif", "Teks Terkecil (pt)", "Orientasi", "Status"
        ])
        w.writerows(fm.rows)
    print(f"CSV SAVED: {out_csv} ({len(fm.rows)} rows)")

    gagal = [r for r in fm.rows if r[7] != "LULUS"]
    print(f"GAGAL COUNT: {len(gagal)}")
    for g in gagal:
        print("  GAGAL:", g)


if __name__ == "__main__":
    build()
