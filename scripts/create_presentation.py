from reportlab.pdfgen import canvas
from reportlab.lib.colors import HexColor, white
from reportlab.lib.utils import ImageReader
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfbase.pdfmetrics import stringWidth
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'outputs', 'RecipeHub_Project_Presentation_Final.pdf')
HERO = os.path.join(ROOT, 'docs', 'presentation-assets', 'recipehub-hero.png')
EDITORIAL = os.path.join(ROOT, 'docs', 'presentation-assets', 'recipehub-editorial.png')
UI_SCREENSHOT = os.path.join(ROOT, 'docs', 'presentation-assets', 'recipehub-ui-screenshot.png')
W, H = 1280, 720
BG = HexColor('#F7F4EE'); INK = HexColor('#26313D'); NAVY = HexColor('#273B52')
MUTED = HexColor('#687584'); BERRY = HexColor('#A44B5B'); AMBER = HexColor('#E8B35F')
MOSS = HexColor('#A8B39B'); LINE = HexColor('#D9D8D1'); PALE = HexColor('#EDE8DE')

pdfmetrics.registerFont(TTFont('Helvetica', 'C:/Windows/Fonts/segoeui.ttf'))
pdfmetrics.registerFont(TTFont('Helvetica-Bold', 'C:/Windows/Fonts/segoeuib.ttf'))
pdfmetrics.registerFont(TTFont('Georgia-Bold', 'C:/Windows/Fonts/georgiab.ttf'))

def wrap(value, font, size, maxw):
    lines, line = [], ''
    for word in value.split():
        test = (line + ' ' + word).strip()
        if stringWidth(test, font, size) <= maxw: line = test
        else:
            if line: lines.append(line)
            line = word
    if line: lines.append(line)
    return lines

def txt(c, x, y, value, size=18, color=INK, font='Helvetica', leading=None, maxw=None):
    c.setFillColor(color); c.setFont(font, size); leading = leading or size * 1.24
    lines = value.split('\n') if maxw is None else wrap(value, font, size, maxw)
    for i, line in enumerate(lines): c.drawString(x, y - i * leading, line)

def fit_text(c, x, y, value, size=18, color=INK, font='Helvetica', maxw=300, min_size=8, leading=None):
    """Draw text at the largest readable size that fits its allocated width."""
    current = size
    while current > min_size and stringWidth(value, font, current) > maxw:
        current -= 0.5
    txt(c, x, y, value, current, color, font, leading=leading, maxw=maxw)

def image(c, path, x, y, w, h, radius=18):
    c.saveState(); p = c.beginPath(); p.roundRect(x, y, w, h, radius); c.clipPath(p, stroke=0, fill=0)
    iw, ih = ImageReader(path).getSize(); scale = max(w / iw, h / ih); dw, dh = iw * scale, ih * scale
    c.drawImage(path, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, preserveAspectRatio=True, mask='auto'); c.restoreState()

def frame(c):
    c.saveState(); c.setStrokeColor(HexColor('#C9B89F')); c.setLineWidth(1.6)
    c.roundRect(24, 24, W - 48, H - 48, 18, fill=0, stroke=1)
    c.setStrokeColor(BERRY); c.setLineWidth(2.4); c.line(48, H - 35, 138, H - 35)
    c.restoreState()

def base(c, n):
    c.setFillColor(BG); c.rect(0, 0, W, H, fill=1, stroke=0)
    c.setStrokeColor(LINE); c.line(72, 45, W - 72, 45)
    txt(c, 72, 25, 'RECIPEHUB', 10, MUTED, 'Helvetica-Bold')
    txt(c, W - 110, 25, f'{n:02d}  /  08', 10, MUTED, 'Helvetica-Bold')
    frame(c)

def heading(c, kicker, title, sub=''):
    txt(c, 72, 665, kicker.upper(), 11, BERRY, 'Helvetica-Bold')
    txt(c, 72, 618, title, 39, NAVY, 'Georgia-Bold', leading=46, maxw=930)
    if sub: txt(c, 72, 550, sub, 18, MUTED, 'Helvetica', leading=24, maxw=800)

def box(c, x, y, w, h, fill=white, stroke=LINE, radius=16):
    c.setFillColor(fill); c.setStrokeColor(stroke); c.setLineWidth(1); c.roundRect(x, y, w, h, radius, fill=1, stroke=1)

def tag(c, x, y, label, fill=BERRY, fg=white, width=None):
    width = width or stringWidth(label, 'Helvetica-Bold', 10) + 32
    c.setFillColor(fill); c.roundRect(x, y, width, 28, 14, fill=1, stroke=0)
    fit_text(c, x + 14, y + 10, label, 10, fg, 'Helvetica-Bold', maxw=width - 28, min_size=8)

def bullet(c, x, y, label, color=AMBER, size=16, maxw=300):
    c.setFillColor(color); c.circle(x, y + 4, 5, fill=1, stroke=0)
    fit_text(c, x + 18, y, label, size, INK, 'Helvetica', maxw=maxw, min_size=12)

c = canvas.Canvas(OUT, pagesize=(W, H))
c.setPageRotation(0)

# 1. Image-led cover
base(c, 1); c.setFillColor(NAVY); c.rect(0, 0, 610, H, fill=1, stroke=0)
txt(c, 78, 626, 'RECIPEHUB', 48, AMBER, 'Georgia-Bold'); txt(c, 82, 525, 'Online Recipe\nSharing Platform', 31, white, 'Georgia-Bold', leading=38)
txt(c, 82, 330, 'Java Servlet + JDBC platform for discovering, sharing and moderating recipes.', 20, HexColor('#D9E0E6'), 'Helvetica', leading=24, maxw=390)
tag(c, 82, 240, 'JAVA WEB PROJECT', AMBER, NAVY)
txt(c, 82, 150, 'TEAM INSIDIOUS', 13, HexColor('#B9C5D0'), 'Helvetica-Bold')
fit_text(c, 82, 119, 'Kuldeep Tyagi (Leader)  ·  Vartika Singh', 16, white, 'Helvetica-Bold', maxw=455)
fit_text(c, 82, 92, 'Harshit Sharma  ·  Vedika', 16, white, 'Helvetica-Bold', maxw=455)
image(c, HERO, 610, 0, 670, 720, 0); c.setFillColor(NAVY); c.setFillAlpha(0.12); c.rect(610, 0, 670, 720, fill=1, stroke=0); c.setFillAlpha(1)
txt(c, 770, 592, 'RECIPE DISCOVERY', 13, white, 'Helvetica-Bold'); txt(c, 770, 540, 'made personal.', 37, white, 'Helvetica-Bold'); frame(c); c.showPage()

# 2. Problem and response
base(c, 2); heading(c, '01  /  CONTEXT', 'The cooking journey is fragmented', 'Search, publish, review and moderate in one web app.')
image(c, EDITORIAL, 72, 120, 500, 345)
box(c, 610, 330, 535, 135); txt(c, 642, 425, 'THE PROBLEM', 11, BERRY, 'Helvetica-Bold'); txt(c, 642, 382, 'Good recipes are scattered across posts, notes and noisy searches.', 25, NAVY, 'Helvetica-Bold', maxw=445)
box(c, 610, 145, 535, 135, NAVY, NAVY); txt(c, 642, 240, 'THE RESPONSE', 11, AMBER, 'Helvetica-Bold'); txt(c, 642, 205, 'Search recipes, submit recipes, rate dishes and moderate content from one place.', 25, white, 'Helvetica-Bold', leading=25, maxw=445)
fit_text(c, 72, 88, 'Member-facing discovery connected to a role-protected admin console.', 16, MUTED, 'Helvetica', maxw=1080); c.showPage()

# 3. User journeys
base(c, 3); heading(c, '02  /  USERS', 'Two roles, one healthier community', 'User contribution and admin control share one consistent workflow.')
txt(c, 80, 438, 'USER JOURNEY', 12, BERRY, 'Helvetica-Bold')
steps = [('01', 'Discover', 'Search, filter and save'), ('02', 'Cook', 'Open clear ingredients and steps'), ('03', 'Contribute', 'Rate, review or share')]
for i, (num, head, body) in enumerate(steps):
    x = 80 + i * 365; c.setFillColor(AMBER if i == 1 else MOSS); c.circle(x + 28, 335, 27, fill=1, stroke=0)
    txt(c, x + 18, 329, num, 12, NAVY, 'Helvetica-Bold'); txt(c, x + 76, 350, head, 23, NAVY, 'Helvetica-Bold'); txt(c, x + 76, 312, body, 15, MUTED, 'Helvetica', maxw=220)
    if i < 2: c.setStrokeColor(BERRY); c.setLineWidth(2); c.line(x + 250, 335, x + 324, 335)
txt(c, 80, 208, 'ADMIN WORKFLOW', 12, BERRY, 'Helvetica-Bold')
for i, label in enumerate(['Review submissions', 'Manage accounts', 'Monitor activity', 'Control settings']):
    x = 80 + i * 285; box(c, x, 105, 230, 58, PALE); fit_text(c, x + 18, 129, label, 16, NAVY, 'Helvetica-Bold', maxw=194, min_size=11)
c.showPage()

# 4. UI and visual experience
base(c, 4); heading(c, '03  /  EXPERIENCE', 'A discovery flow built for real cooks', 'Live RecipeHub interface: responsive navigation, bilingual controls and recipe discovery.')
image(c, UI_SCREENSHOT, 72, 105, 710, 365)
box(c, 800, 105, 365, 365); txt(c, 835, 422, 'WHAT THE USER CAN DO', 11, BERRY, 'Helvetica-Bold')
for i, item in enumerate(['Search by dish or ingredient', 'Filter by category, region and diet', 'Open clean, readable recipe steps', 'Save favourites for later', 'Leave a rating and useful comment', 'Move from discovery to contribution']): bullet(c, 840, 374 - i * 42, item, AMBER if i % 2 == 0 else MOSS, 15)
txt(c, 72, 82, 'HTML5/CSS3 · English-Hindi UI · modal forms · saved recipes · loading states · toast feedback', 15, MUTED, 'Helvetica', maxw=1080)
c.showPage()

# 5. Architecture
base(c, 5); heading(c, '04  /  ARCHITECTURE', 'Clear layers keep the product dependable', 'Browser / Servlets / services / JDBC DAOs / H2')
layers = [('BROWSER', 'HTML5 · CSS3 · JS'), ('SERVLETS', 'Jakarta 6.0 · Jackson'), ('SERVICE', 'Validation · sessions'), ('JDBC DAO', 'Prepared SQL · mapping'), ('H2', 'Users · recipes · reviews')]
for i, (head, body) in enumerate(layers):
    x = 75 + i * 240; box(c, x, 300, 190, 112, NAVY if i == 2 else white, NAVY if i == 2 else LINE)
    fit_text(c, x + 18, 370, head, 12, AMBER if i == 2 else BERRY, 'Helvetica-Bold', maxw=154, min_size=9); txt(c, x + 18, 334, body, 14, white if i == 2 else INK, 'Helvetica', maxw=150)
    if i < 4: c.setStrokeColor(BERRY); c.setLineWidth(2); c.line(x + 190, 356, x + 232, 356)
txt(c, 80, 225, 'ENGINEERING FOUNDATION', 13, BERRY, 'Helvetica-Bold'); txt(c, 80, 184, 'Services validate requests. DAOs isolate SQL. H2 enforces relationships.', 18, NAVY, 'Helvetica', maxw=1070)
txt(c, 80, 105, 'Java 17+ · release 17 · Tomcat 10.1+ · H2 · Jackson · bounded ExecutorService', 15, MUTED, 'Helvetica', maxw=1060); c.showPage()

# 6. Data and security
base(c, 6); heading(c, '05  /  DATA', 'Publishing comes with built-in trust', 'H2 stores the community loop: users, recipes, reviews, settings and activity logs.')
image(c, EDITORIAL, 72, 115, 385, 350)
box(c, 510, 338, 300, 127, MOSS); fit_text(c, 535, 425, 'USERS', 16, NAVY, 'Helvetica-Bold', maxw=250); fit_text(c, 535, 383, 'Identity, roles and profiles', 17, INK, 'Helvetica', maxw=250)
box(c, 845, 338, 300, 127, AMBER); fit_text(c, 870, 425, 'RECIPES', 16, NAVY, 'Helvetica-Bold', maxw=250); fit_text(c, 870, 383, 'Content, status and ownership', 17, INK, 'Helvetica', maxw=250)
box(c, 510, 150, 300, 127, PALE); fit_text(c, 535, 237, 'REVIEWS', 16, BERRY, 'Helvetica-Bold', maxw=250); fit_text(c, 535, 195, 'One rating per user and recipe', 17, INK, 'Helvetica', maxw=250)
box(c, 845, 150, 300, 127, NAVY); fit_text(c, 870, 237, 'ACTIVITY LOG', 16, AMBER, 'Helvetica-Bold', maxw=250); fit_text(c, 870, 195, 'Asynchronous audit trail', 17, white, 'Helvetica', maxw=250)
txt(c, 510, 95, 'Prepared SQL · foreign keys · PBKDF2-HMAC-SHA256 · recipe approval status', 15, MUTED, 'Helvetica', maxw=640); c.showPage()

# 7. Review 1 and Review 2 rubric evidence
base(c, 7); heading(c, '06  /  ACADEMIC REVIEWS', 'Both reviews have concrete evidence', 'Review 1: solution, Java, JDBC and servlets · Review 2: quality, teamwork and innovation.')
stats = [('33', 'AUTOMATED TESTS'), ('0', 'FAILURES / ERRORS'), ('4', 'TEAM CONTRIBUTORS')]
for i, (value, label) in enumerate(stats):
    x = 75 + i * 385; box(c, x, 435, 345, 72, PALE if i != 1 else NAVY)
    txt(c, x + 20, 460, value, 23, BERRY if i != 1 else AMBER, 'Helvetica-Bold')
    fit_text(c, x + 78, 463, label, 13, NAVY if i != 1 else white, 'Helvetica-Bold', maxw=245, min_size=10)
evidence = [
    ('REVIEW 1 · 8 + 10 + 8 + 7 MARKS', 'Problem understanding and role workflows · Core Java records, generics, exceptions and concurrency · HikariCP/JDBC/H2 · Jakarta Servlet/web integration.'),
    ('REVIEW 2 · CODE QUALITY & TESTING · 10 MARKS', '33 tests cover servlet roles, CSRF, validation, credential migration, admin settings and password resets, approved reviews, rollback and JDBC concurrency.'),
    ('REVIEW 2 · TEAMWORK · 5 + INNOVATION · 2', 'Four teammate accounts have merged, reviewed pull-request evidence. English/Hindi discovery, source-attributed imagery, moderation, async audit logging and repeatable deployment scripts add innovation.'),
]
for i, (head, body) in enumerate(evidence):
    y = 325 - i * 105
    box(c, 75, y, 1130, 88, white)
    txt(c, 95, y + 61, head, 11, BERRY, 'Helvetica-Bold')
    fit_text(c, 95, y + 32, body, 15, INK, 'Helvetica', maxw=1080, min_size=12)
txt(c, 80, 80, 'Isolated final-WAR workflow passed; verify the activity feed and full account/settings flow on the persistent deployment.', 13, MUTED, 'Helvetica', maxw=1080); c.showPage()

# 8. Delivery
base(c, 8); image(c, HERO, 0, 0, 500, 720, 0); c.setFillColor(NAVY); c.setFillAlpha(0.18); c.rect(0, 0, 500, 720, fill=1, stroke=0); c.setFillAlpha(1)
txt(c, 72, 625, '07  /  DELIVERY', 11, AMBER, 'Helvetica-Bold'); txt(c, 72, 555, 'From build\nto live demo', 48, white, 'Georgia-Bold', leading=57); txt(c, 72, 405, 'Start Tomcat, open RecipeHub and demonstrate the user portal, recipe form, reviews and admin console.', 19, HexColor('#E4EBF0'), 'Helvetica', leading=27, maxw=350)
box(c, 590, 445, 570, 120, white); txt(c, 625, 525, 'LIVE DEMO FLOW', 11, BERRY, 'Helvetica-Bold'); txt(c, 625, 478, 'User portal / recipe form / review / admin console', 20, NAVY, 'Helvetica-Bold', maxw=485)
box(c, 590, 280, 270, 115, PALE); txt(c, 620, 355, 'RUN', 11, BERRY, 'Helvetica-Bold'); txt(c, 620, 318, 'Java 17+ runtime\nMaven release 17', 20, NAVY, 'Helvetica-Bold', leading=26)
box(c, 890, 280, 270, 115, AMBER); txt(c, 920, 355, 'SUBMIT', 11, NAVY, 'Helvetica-Bold'); txt(c, 920, 318, 'WAR file\nGitHub URL', 20, NAVY, 'Helvetica-Bold', leading=26)
fit_text(c, 590, 200, 'RecipeHub  /  Online Recipe Sharing Platform', 16, MUTED, 'Helvetica-Bold', maxw=500); txt(c, 590, 165, 'target/recipehub.war · Tomcat 10.1+', 18, NAVY, 'Helvetica', maxw=500)
fit_text(c, 590, 118, 'GitHub: https://github.com/tyagikuldeep151-cell/RecipeHub-java-web-project', 13, BERRY, 'Helvetica-Bold', maxw=610, min_size=10); frame(c)
c.save(); print(OUT)
