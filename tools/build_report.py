from pathlib import Path
import textwrap


ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "Week6_Final_Project_Report.pdf"
PAGE_WIDTH = 612
PAGE_HEIGHT = 792


class Page:
    def __init__(self, number):
        self.ops = []
        self.images = {}
        self.y = 740
        self.ops.extend([
            "0.035 0.105 0.20 rg 0 768 612 24 re f",
            "0.08 0.45 0.62 rg 0 0 612 7 re f",
        ])
        self.text(42, 778, "WEEK 6  /  JAVA APPLICATION DEVELOPMENT", 8, "F2", "1 1 1")
        self.text(540, 778, f"{number:02d}", 8, "F2", "1 1 1")

    def text(self, x, y, value, size=10, font="F1", color="0.12 0.17 0.22"):
        value = value.encode("latin-1", "replace").decode("latin-1")
        value = value.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
        self.ops.append(
            f"{color} rg BT /{font} {size} Tf 1 0 0 1 {x:.1f} {y:.1f} Tm ({value}) Tj ET"
        )

    def title(self, value):
        self.text(42, self.y, value, 21, "F2", "0.035 0.105 0.20")
        self.y -= 32

    def section(self, value):
        self.y -= 3
        self.text(42, self.y, value.upper(), 9, "F2", "0.08 0.45 0.62")
        self.y -= 17

    def paragraph(self, value, width=92, size=9.5, leading=13, x=42):
        for line in textwrap.wrap(value, width=width, break_long_words=False, break_on_hyphens=False) or [""]:
            self.text(x, self.y, line, size)
            self.y -= leading
        self.y -= 5

    def bullet(self, value, width=88, size=9.2, leading=12):
        lines = textwrap.wrap(value, width=width, break_long_words=False, break_on_hyphens=False)
        if lines:
            self.text(48, self.y, "- " + lines[0], size)
            self.y -= leading
            for line in lines[1:]:
                self.text(59, self.y, line, size)
                self.y -= leading
        self.y -= 3

    def image(self, name, relative_path, max_width=526, max_height=560):
        path = ROOT / relative_path
        width, height = jpeg_dimensions(path.read_bytes())
        scale = min(max_width / width, max_height / height)
        draw_width = width * scale
        draw_height = height * scale
        x = (PAGE_WIDTH - draw_width) / 2
        bottom = self.y - draw_height
        self.images[name] = path
        self.ops.extend([
            "0.82 0.87 0.90 RG",
            f"{x - 1:.1f} {bottom - 1:.1f} {draw_width + 2:.1f} {draw_height + 2:.1f} re S",
            f"q {draw_width:.2f} 0 0 {draw_height:.2f} {x:.2f} {bottom:.2f} cm /{name} Do Q",
        ])
        self.y = bottom - 16

    def footer(self):
        self.text(42, 20, "Student Management System  |  Project report", 7, "F1", "0.37 0.43 0.48")


def jpeg_dimensions(data):
    if data[:2] != b"\xff\xd8":
        raise ValueError("Screenshot is not a JPEG image.")
    index = 2
    while index < len(data):
        if data[index] != 0xFF:
            index += 1
            continue
        while index < len(data) and data[index] == 0xFF:
            index += 1
        marker = data[index]
        index += 1
        if marker in (0xD8, 0xD9) or 0xD0 <= marker <= 0xD7:
            continue
        length = int.from_bytes(data[index:index + 2], "big")
        if marker in (0xC0, 0xC1, 0xC2, 0xC3, 0xC5, 0xC6, 0xC7, 0xC9, 0xCA, 0xCB, 0xCD, 0xCE, 0xCF):
            height = int.from_bytes(data[index + 3:index + 5], "big")
            width = int.from_bytes(data[index + 5:index + 7], "big")
            return width, height
        index += length
    raise ValueError("Could not read screenshot dimensions.")


pages = []

page = Page(1)
page.text(58, 655, "WEEK 6 FINAL PROJECT", 14, "F2", "0.08 0.45 0.62")
page.text(58, 612, "STUDENT MANAGEMENT", 29, "F2", "0.035 0.105 0.20")
page.text(58, 578, "SYSTEM", 29, "F2", "0.035 0.105 0.20")
page.text(60, 545, "Java Application Development  |  Final Project", 12)
page.ops.append("0.08 0.45 0.62 rg 58 520 496 2 re f")
page.section("Introduction")
page.paragraph(
    "A menu-driven Java console application to manage student records by ID. It supports add, view, "
    "search, update, and delete operations, saves records to CSV, and generates a background summary."
)
page.section("Objective")
page.paragraph(
    "Apply the concepts learned during the six-week Java internship in one working, testable application: "
    "object-oriented design, collections, input and file error handling, persistence, interfaces, "
    "abstraction, and multithreading."
)
page.text(60, 390, "PREPARED BY", 9, "F2", "0.08 0.45 0.62")
page.text(60, 366, "Name: __________________________________________", 10)
page.text(60, 342, "Student ID: ______________________________________", 10)
page.section("Chosen project")
page.paragraph(
    "Student Management System. The sample dataset and screenshots are included with the source project."
)
pages.append(page)

page = Page(2)
page.title("Features and Project Structure")
page.section("Implemented features")
for item in [
    "Add student records with positive IDs, names, courses, age, and marks.",
    "View records sorted by ID, search, update, and delete.",
    "Reject duplicate IDs and invalid values with clear messages.",
    "Load and save UTF-8 CSV with quoted commas and quotation marks.",
    "List unique courses and calculate student statistics on a worker thread.",
    "Run a dependency-free integration test for CRUD, validation, CSV escaping, and persistence.",
]:
    page.bullet(item)
page.section("Architecture")
for item in [
    "App starts the program and selects the data file.",
    "ConsoleApp owns menu interaction and user input validation.",
    "StudentService owns student operations and a HashMap keyed by student ID.",
    "StudentRepository defines the persistence contract; CsvStudentRepository implements it.",
    "Person is an abstract base class; Student is the validated domain model.",
    "StudentSummaryTask computes report statistics from a stable snapshot.",
]:
    page.bullet(item)
page.section("Project structure")
for line in [
    "src/main/java/.../App.java",
    "src/main/java/.../domain/{Person,Student}.java",
    "src/main/java/.../persistence/{StudentRepository,CsvStudentRepository}.java",
    "src/main/java/.../service/StudentService.java",
    "src/main/java/.../ui/ConsoleApp.java",
    "src/main/java/.../report/StudentSummaryTask.java",
    "src/test/java/.../StudentServiceTest.java  |  data/students.csv  |  scripts/",
]:
    page.text(52, page.y, line, 8.7, "F3")
    page.y -= 13
page.y -= 6
page.section("How to run")
page.paragraph(
    "From the project directory run scripts/run.ps1. Run scripts/test.ps1 to compile and execute the "
    "integration checks. The README contains direct javac/java commands for systems that restrict PowerShell scripts."
)
pages.append(page)

page = Page(3)
page.title("Java Concepts and Service Code")
page.section("Concepts applied")
for item in [
    "Encapsulation: immutable, private domain state and constructor validation.",
    "Inheritance and abstraction: Student extends abstract Person.",
    "Interfaces and polymorphism: CsvStudentRepository implements StudentRepository.",
    "Collections: HashMap lookup, ArrayList views/snapshots, and HashSet course uniqueness.",
    "Exceptions: invalid input is retried and file failures are reported.",
    "Multithreading: summary work runs over a snapshot on a named worker thread.",
]:
    page.bullet(item, width=89, size=8.7, leading=11)
page.section("Source code capture - service layer")
page.image("ServiceCode", "screenshots/student-service-code.jpg", max_width=526, max_height=510)
pages.append(page)

page = Page(4)
page.title("Persistence and Source Code")
page.paragraph(
    "Student records are stored in data/students.csv. The repository validates the CSV header and row fields, "
    "quotes embedded commas and quotes, and writes to a temporary file before replacing the target."
)
page.section("Source code capture - CSV repository")
page.image("CsvCode", "screenshots/csv-repository-code.jpg", max_width=526, max_height=575)
pages.append(page)

page = Page(5)
page.title("Output Screenshot - CRUD Workflow")
page.paragraph(
    "Captured from a real scripted console run. This section shows startup, add, view, search, and update."
)
page.image("CrudFirst", "screenshots/student-management-output.jpg", max_width=526, max_height=570)
pages.append(page)

page = Page(6)
page.title("Output Screenshot - Summary and Records")
page.paragraph(
    "The second part shows the distinct-course list, background summary, delete operation, and updated records."
)
page.image("CrudSecond", "screenshots/student-management-output-continued.jpg",
           max_width=526, max_height=570)
pages.append(page)

page = Page(7)
page.title("Persistence, Challenges, and Conclusion")
page.section("Persistence after restart")
page.paragraph(
    "After the first run, the application is restarted against the same CSV file. The resulting records remain available."
)
page.image("Persistence", "screenshots/persistence-output.jpg", max_width=500, max_height=285)
page.section("Challenges and solutions")
for item in [
    "CSV escaping: a round-trip test covers names/courses containing commas and quotes.",
    "Reliable writes: changes are persisted before in-memory state is replaced; atomic file move is used when available.",
    "Thread safety: background calculations use a snapshot rather than the live HashMap.",
    "Robust input: numeric values and domain ranges are checked without terminating the menu.",
]:
    page.bullet(item, width=92, size=8.5, leading=11)
page.section("Conclusion")
page.paragraph(
    "The project combines Java OOP, collections, exception handling, CSV persistence, interfaces, an abstract class, "
    "and multithreading in a small functional system. Separating the UI, service, domain, and repository makes "
    "the program testable and ready for future extension."
)
pages.append(page)

objects = [None]


def add_object(value):
    objects.append(value)
    return len(objects) - 1


regular_font = add_object(b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>")
bold_font = add_object(b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>")
code_font = add_object(b"<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>")
pages_id = add_object(b"")
page_ids = []
for page in pages:
    if page.y < 35:
        raise ValueError(f"Page content overlaps the footer on report page {len(page_ids) + 1}.")
    page.footer()
    xobjects = {}
    for name, path in page.images.items():
        image_data = path.read_bytes()
        width, height = jpeg_dimensions(image_data)
        image_id = add_object(
            b"<< /Type /XObject /Subtype /Image /Width " + str(width).encode()
            + b" /Height " + str(height).encode()
            + b" /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length "
            + str(len(image_data)).encode() + b" >>\nstream\n" + image_data + b"\nendstream"
        )
        xobjects[name] = image_id
    stream_data = "\n".join(page.ops).encode("latin-1")
    stream_id = add_object(
        b"<< /Length " + str(len(stream_data)).encode() + b" >>\nstream\n"
        + stream_data + b"\nendstream"
    )
    xobject_entries = " ".join(f"/{name} {object_id} 0 R" for name, object_id in xobjects.items())
    page_id = add_object(
        f"<< /Type /Page /Parent {pages_id} 0 R /MediaBox [0 0 {PAGE_WIDTH} {PAGE_HEIGHT}] "
        f"/Resources << /Font << /F1 {regular_font} 0 R /F2 {bold_font} 0 R /F3 {code_font} 0 R >> "
        f"/XObject << {xobject_entries} >> >> /Contents {stream_id} 0 R >>".encode()
    )
    page_ids.append(page_id)

objects[pages_id] = (
    f"<< /Type /Pages /Kids [ {' '.join(f'{page_id} 0 R' for page_id in page_ids)} ] "
    f"/Count {len(page_ids)} >>".encode()
)
catalog_id = add_object(f"<< /Type /Catalog /Pages {pages_id} 0 R >>".encode())

pdf = bytearray(b"%PDF-1.4\n%\xe2\xe3\xcf\xd3\n")
offsets = [0]
for object_number, value in enumerate(objects[1:], 1):
    offsets.append(len(pdf))
    pdf.extend(f"{object_number} 0 obj\n".encode())
    pdf.extend(value)
    pdf.extend(b"\nendobj\n")
xref_offset = len(pdf)
pdf.extend(f"xref\n0 {len(objects)}\n".encode())
pdf.extend(b"0000000000 65535 f \n")
for offset in offsets[1:]:
    pdf.extend(f"{offset:010d} 00000 n \n".encode())
pdf.extend(
    f"trailer\n<< /Size {len(objects)} /Root {catalog_id} 0 R >>\n"
    f"startxref\n{xref_offset}\n%%EOF\n".encode()
)
OUTPUT.write_bytes(pdf)
print(f"Created {OUTPUT} ({len(pdf)} bytes, {len(pages)} pages)")
