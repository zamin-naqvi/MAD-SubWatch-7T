import html
import os
import subprocess

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "docs", "diagrams")
FONT = os.path.join(HERE, "..", "app", "src", "main", "res", "font").replace("\\", "/")
EDGE = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"

INK = "#121316"
INK2 = "#5D6070"
LINE = "#B8BBC9"
BG = "#F1F2F7"
CARD = "#FFFFFF"
SOFT = {"purple": "#EEEAFF", "teal": "#E1F7F1", "yellow": "#FFF4D6", "pink": "#FFE6EB", "blue": "#E6EEFF", "grey": "#EFF0F4"}
STRONG = {"purple": "#7A68E8", "teal": "#1FA874", "yellow": "#C98A00", "pink": "#EC4459", "blue": "#3C6FE0", "grey": "#6C7A93"}


class Diagram:
    def __init__(self, name, w, h):
        self.name, self.w, self.h = name, w, h
        self.nodes, self.edges, self.svg = [], [], []
        self.nid = 2

    def _id(self):
        self.nid += 1
        return f"n{self.nid}"

    def box(self, x, y, w, h, label, fill=CARD, stroke=None, color=INK, size=15, bold=False, radius=16, sub=None, dash=False):
        i = self._id()
        style = (f"rounded=1;arcSize={int(radius * 100 / max(1, min(w, h)))};whiteSpace=wrap;html=1;fillColor={fill};"
                 f"strokeColor={stroke or 'none'};fontColor={color};fontSize={size};fontFamily=Urbanist;"
                 f"fontStyle={1 if bold else 0};{'dashed=1;' if dash else ''}")
        value = html.escape(label) + (f"<br><font style='font-size:{size - 3}px' color='{INK2}'>{html.escape(sub)}</font>" if sub else "")
        self.nodes.append((i, value, style, x, y, w, h))
        sw = f'stroke="{stroke}" stroke-width="1.5"' if stroke else 'stroke="none"'
        if dash and stroke:
            sw += ' stroke-dasharray="7 5"'
        self.svg.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{radius}" fill="{fill}" {sw}/>')
        lines = [label] + ([sub] if sub else [])
        total = size * 1.25 + (sub and (size - 3) * 1.3 or 0)
        ty = y + h / 2 - total / 2 + size * 0.95
        self.svg.append(f'<text x="{x + w / 2}" y="{ty}" text-anchor="middle" font-size="{size}" font-weight="{700 if bold else 600}" fill="{color}">{html.escape(label)}</text>')
        if sub:
            self.svg.append(f'<text x="{x + w / 2}" y="{ty + size * 1.3}" text-anchor="middle" font-size="{size - 3}" font-weight="500" fill="{INK2}">{html.escape(sub)}</text>')
        return i, (x, y, w, h)

    def ellipse(self, cx, cy, w, h, label, fill=CARD, stroke=INK, size=14):
        i = self._id()
        style = f"ellipse;whiteSpace=wrap;html=1;fillColor={fill};strokeColor={stroke};fontColor={INK};fontSize={size};fontFamily=Urbanist;"
        self.nodes.append((i, html.escape(label), style, cx - w / 2, cy - h / 2, w, h))
        self.svg.append(f'<ellipse cx="{cx}" cy="{cy}" rx="{w / 2}" ry="{h / 2}" fill="{fill}" stroke="{stroke}" stroke-width="1.6"/>')
        self.svg.append(f'<text x="{cx}" y="{cy + size * 0.35}" text-anchor="middle" font-size="{size}" font-weight="600" fill="{INK}">{html.escape(label)}</text>')
        return i, (cx - w / 2, cy - h / 2, w, h)

    def actor(self, cx, top, label):
        i = self._id()
        style = f"shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;fillColor={CARD};strokeColor={INK};fontFamily=Urbanist;fontSize=15;fontStyle=1;fontColor={INK};"
        self.nodes.append((i, html.escape(label), style, cx - 20, top, 40, 80))
        s = self.svg
        s.append(f'<circle cx="{cx}" cy="{top + 12}" r="12" fill="{CARD}" stroke="{INK}" stroke-width="2"/>')
        s.append(f'<line x1="{cx}" y1="{top + 24}" x2="{cx}" y2="{top + 55}" stroke="{INK}" stroke-width="2"/>')
        s.append(f'<line x1="{cx - 20}" y1="{top + 34}" x2="{cx + 20}" y2="{top + 34}" stroke="{INK}" stroke-width="2"/>')
        s.append(f'<line x1="{cx}" y1="{top + 55}" x2="{cx - 16}" y2="{top + 80}" stroke="{INK}" stroke-width="2"/>')
        s.append(f'<line x1="{cx}" y1="{top + 55}" x2="{cx + 16}" y2="{top + 80}" stroke="{INK}" stroke-width="2"/>')
        s.append(f'<text x="{cx}" y="{top + 104}" text-anchor="middle" font-size="15" font-weight="700" fill="{INK}">{html.escape(label)}</text>')
        return i, (cx - 20, top, 40, 80)

    def text(self, x, y, label, size=14, color=INK2, anchor="start", bold=False):
        i = self._id()
        align = {"start": "left", "middle": "center", "end": "right"}[anchor]
        style = f"text;html=1;align={align};verticalAlign=middle;fontFamily=Urbanist;fontSize={size};fontColor={color};fontStyle={1 if bold else 0};"
        w = len(label) * size * 0.58
        bx = x if anchor == "start" else (x - w / 2 if anchor == "middle" else x - w)
        self.nodes.append((i, html.escape(label), style, bx, y - size, w, size * 1.6))
        self.svg.append(f'<text x="{x}" y="{y}" text-anchor="{anchor}" font-size="{size}" font-weight="{700 if bold else 600}" fill="{color}">{html.escape(label)}</text>')

    def edge(self, a, b, label=None, dash=False, arrow=True, color=LINE, pa=None, pb=None, lx=0.5, ly=0.5):
        (ia, ra), (ib, rb) = a, b
        p1 = pa or anchor_point(ra, rb)
        p2 = pb or anchor_point(rb, ra)
        style = (f"endArrow={'block' if arrow else 'none'};endFill=1;html=1;strokeColor={color};strokeWidth=1.6;"
                 f"fontFamily=Urbanist;fontSize=12;fontColor={INK2};{'dashed=1;' if dash else ''}")
        self.edges.append((self._id(), ia, ib, style, label))
        d = ' stroke-dasharray="7 5"' if dash else ""
        m = ' marker-end="url(#arrow)"' if arrow else ""
        self.svg.append(f'<line x1="{p1[0]}" y1="{p1[1]}" x2="{p2[0]}" y2="{p2[1]}" stroke="{color}" stroke-width="1.6"{d}{m}/>')
        if label:
            mx = p1[0] + (p2[0] - p1[0]) * lx
            my = p1[1] + (p2[1] - p1[1]) * ly
            tw = len(label) * 6.6 + 14
            self.svg.append(f'<rect x="{mx - tw / 2}" y="{my - 11}" width="{tw}" height="20" rx="10" fill="{BG}"/>')
            self.svg.append(f'<text x="{mx}" y="{my + 4}" text-anchor="middle" font-size="11.5" font-weight="600" fill="{INK2}">{html.escape(label)}</text>')

    def save(self):
        os.makedirs(OUT, exist_ok=True)
        cells = ['<mxCell id="0"/>', '<mxCell id="1" parent="0"/>']
        for i, v, st, x, y, w, h in self.nodes:
            cells.append(f'<mxCell id="{i}" value="{html.escape(v)}" style="{st}" vertex="1" parent="1"><mxGeometry x="{x:.0f}" y="{y:.0f}" width="{w:.0f}" height="{h:.0f}" as="geometry"/></mxCell>')
        for i, a, b, st, label in self.edges:
            cells.append(f'<mxCell id="{i}" value="{html.escape(label or "")}" style="{st}" edge="1" parent="1" source="{a}" target="{b}"><mxGeometry relative="1" as="geometry"/></mxCell>')
        xml = (f'<mxfile host="drawio"><diagram name="{self.name}"><mxGraphModel dx="1200" dy="800" grid="1" gridSize="10" page="1" '
               f'pageWidth="{self.w}" pageHeight="{self.h}" background="{BG}"><root>{"".join(cells)}</root></mxGraphModel></diagram></mxfile>')
        with open(os.path.join(OUT, self.name + ".drawio"), "w", encoding="utf-8") as f:
            f.write(xml)
        svg = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{self.w}" height="{self.h}" viewBox="0 0 {self.w} {self.h}">'
               f'<defs><marker id="arrow" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="8" markerHeight="8" orient="auto-start-reverse">'
               f'<path d="M0,0 L10,5 L0,10 z" fill="{LINE}"/></marker></defs>'
               f'<rect width="100%" height="100%" fill="{BG}"/>{"".join(self.svg)}</svg>')
        page = (f'<html><head><style>@font-face{{font-family:U;src:url("file:///{FONT}/urbanist_600.ttf");font-weight:600}}'
                f'@font-face{{font-family:U;src:url("file:///{FONT}/urbanist_700.ttf");font-weight:700}}'
                f'@font-face{{font-family:U;src:url("file:///{FONT}/urbanist_500.ttf");font-weight:500}}'
                f'html,body{{margin:0;padding:0;background:{BG}}}svg{{display:block;font-family:U}}</style></head><body>{svg}</body></html>')
        hp = os.path.join(OUT, self.name + ".html")
        with open(hp, "w", encoding="utf-8") as f:
            f.write(page)
        png = os.path.join(OUT, self.name + ".png")
        subprocess.run([EDGE, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=2",
                        f"--window-size={self.w},{self.h}", f"--screenshot={png}", "file:///" + hp.replace("\\", "/")],
                       stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=120)
        os.remove(hp)
        print("saved", self.name, os.path.exists(png))


def anchor_point(r, other):
    x, y, w, h = r
    ox, oy, ow, oh = other
    cx, cy = x + w / 2, y + h / 2
    tx, ty = ox + ow / 2, oy + oh / 2
    dx, dy = tx - cx, ty - cy
    if dx == 0 and dy == 0:
        return cx, cy
    if abs(dx) * h > abs(dy) * w:
        sx = cx + (w / 2 if dx > 0 else -w / 2)
        return sx, cy + dy * (w / 2) / abs(dx)
    sy = cy + (h / 2 if dy > 0 else -h / 2)
    return cx + dx * (h / 2) / abs(dy), sy


def use_case():
    d = Diagram("use_case_diagram", 1500, 1040)
    d.text(750, 46, "SubWatch use case diagram", size=24, color=INK, anchor="middle", bold=True)
    d.box(250, 80, 1000, 930, "", fill=CARD, stroke="#D6D9E4", radius=28)
    d.text(280, 118, "SubWatch Android app", size=16, color=INK2, bold=True)
    user = d.actor(110, 470, "User")
    fb = d.actor(1390, 250, "Firebase")
    sysa = d.actor(1390, 760, "Android system")
    left = ["Register", "Log in", "Reset password", "Log out", "View dashboard", "View analytics", "Change settings", "Send feedback"]
    mid = ["Add subscription", "View subscriptions", "View details", "Edit subscription", "Delete subscription", "Pause or resume", "Search, filter, sort", "View activity history"]
    L, M = {}, {}
    for k, name in enumerate(left):
        L[name] = d.ellipse(450, 175 + k * 108, 250, 62, name, fill=SOFT["purple"], stroke=STRONG["purple"])
    for k, name in enumerate(mid):
        M[name] = d.ellipse(780, 175 + k * 108, 260, 62, name, fill=SOFT["teal"], stroke=STRONG["teal"])
    val = d.ellipse(1095, 285, 210, 58, "Validate input", fill=SOFT["yellow"], stroke=STRONG["yellow"])
    conf = d.ellipse(1095, 615, 210, 58, "Confirm delete", fill=SOFT["pink"], stroke=STRONG["pink"])
    rem = d.ellipse(1095, 900, 210, 58, "Renewal reminder", fill=SOFT["blue"], stroke=STRONG["blue"])
    for n in left:
        d.edge(user, L[n], arrow=False, color="#9EA2B3")
    for n in ["Add subscription", "View subscriptions", "Edit subscription", "Delete subscription", "Pause or resume"]:
        x, y, w, h = M[n][1]
        d.edge(user, M[n], arrow=False, color="#C9CCD8", pb=(x, y + h / 2))
    d.edge(M["Add subscription"], val, "include", dash=True, color=STRONG["yellow"])
    d.edge(M["Edit subscription"], val, "include", dash=True, color=STRONG["yellow"])
    d.edge(M["Delete subscription"], conf, "include", dash=True, color=STRONG["pink"])
    d.edge(M["Search, filter, sort"], M["View subscriptions"], "extend", dash=True, color=STRONG["teal"],
           pa=(780, 175 + 6 * 108 - 31), pb=(700, 175 + 108 + 31), lx=0.25, ly=0.25)
    for n in [val, conf]:
        pass
    d.edge(fb, val, arrow=False, color="#9EA2B3")
    x, y, w, h = M["View subscriptions"][1]
    d.edge(fb, M["View subscriptions"], arrow=False, color="#C9CCD8", pb=(x + w, y + h / 2))
    x, y, w, h = M["View activity history"][1]
    d.edge(fb, M["View activity history"], arrow=False, color="#C9CCD8", pb=(x + w, y + h / 2))
    d.edge(sysa, rem, arrow=False, color="#9EA2B3")
    d.edge(user, rem, arrow=False, color="#C9CCD8", pa=(130, 540), pb=(990, 900))
    d.text(280, 990, "Solid lines: actor takes part.   Dashed: include or extend.", size=13)
    d.save()


def architecture():
    d = Diagram("architecture_diagram", 1600, 1180)
    d.text(800, 46, "SubWatch architecture", size=24, color=INK, anchor="middle", bold=True)
    lanes = [
        (80, "Screens (Activities)", "purple"),
        (300, "Fragments in MainActivity", "teal"),
        (480, "Adapters and custom views", "yellow"),
        (660, "Logic and model classes", "blue"),
        (900, "Storage and Firebase", "pink"),
    ]
    for y, title, col in lanes:
        d.box(40, y, 1520, 170 if y != 900 else 220, "", fill=CARD, stroke=None, radius=26)
        d.text(70, y + 34, title, size=16, color=STRONG[col], bold=True)
    acts = ["SplashActivity", "OnboardingActivity", "LoginActivity", "SignupActivity", "MainActivity", "DetailActivity", "EditActivity", "ActivityLogActivity"]
    A = {}
    for k, n in enumerate(acts):
        A[n] = d.box(70 + k * 186, 140, 168, 70, n, fill=SOFT["purple"], size=13, bold=True, sub="activity_" + n.replace("Activity", "").lower() + ".xml" if n not in ("ActivityLogActivity",) else "activity_log.xml")
    for k in range(len(acts) - 1):
        if acts[k] in ("SignupActivity",):
            continue
        d.edge(A[acts[k]], A[acts[k + 1]], color=STRONG["purple"])
    d.text(800, 236, "Intent navigation: the selected subscription id and name go to Detail and Edit with putExtra", size=12.5, anchor="middle")
    frs = ["HomeFragment", "SubscriptionsFragment", "AnalyticsFragment", "SettingsFragment"]
    F = {}
    for k, n in enumerate(frs):
        F[n] = d.box(330 + k * 250, 350, 220, 70, n, fill=SOFT["teal"], size=13.5, bold=True, sub="BottomNavigationView tab")
    d.edge(A["MainActivity"], F["SubscriptionsFragment"], "FragmentManager", color=STRONG["teal"], pa=(70 + 4 * 186 + 84, 210), pb=(330 + 250 + 110, 350))
    ads = ["SubscriptionAdapter", "UpcomingAdapter", "ArrayAdapter (ListView)", "Charts: Bar, Line, Donut", "LogoView, EdgeBlurLayout"]
    D = {}
    for k, n in enumerate(ads):
        D[n] = d.box(90 + k * 292, 530, 268, 70, n, fill=SOFT["yellow"], size=13.5, bold=True,
                     sub=["RecyclerView + CardView", "Home renewals row", "Activity history", "Home and Analytics", "Logos and blur"][k])
    d.edge(F["SubscriptionsFragment"], D["SubscriptionAdapter"], color=STRONG["yellow"])
    d.edge(F["HomeFragment"], D["UpcomingAdapter"], color=STRONG["yellow"])
    d.edge(A["ActivityLogActivity"], D["ArrayAdapter (ListView)"], color=STRONG["yellow"], pa=(70 + 7 * 186 + 84, 210), pb=(90 + 2 * 292 + 200, 530))
    logic = ["SubscriptionRepository", "Insights", "Prefs", "ActivityLog", "Subscription", "UserProfile"]
    G = {}
    for k, n in enumerate(logic):
        G[n] = d.box(80 + k * 245, 720, 225, 70, n, fill=SOFT["blue"], size=13.5, bold=True,
                     sub=["CRUD + LiveData", "totals, charts, tips", "SharedPreferences", "Realtime Database log", "model: 16 fields", "model: user settings"][k])
    d.edge(F["SubscriptionsFragment"], G["SubscriptionRepository"], "LiveData", color=STRONG["blue"], pa=(330 + 250 + 40, 420), pb=(192, 720), lx=0.55, ly=0.55)
    d.edge(F["AnalyticsFragment"], G["Insights"], color=STRONG["blue"], pa=(330 + 500 + 110, 420), pb=(80 + 245 + 112, 720))
    d.edge(F["SettingsFragment"], G["Prefs"], color=STRONG["blue"], pa=(330 + 750 + 110, 420), pb=(80 + 490 + 112, 720))
    store = [("Firebase Authentication", "email and password"), ("Cloud Firestore", "users/{uid}/subscriptions"), ("Realtime Database", "activity, feedback"),
             ("SharedPreferences", "subwatch_prefs"), ("WorkManager", "ReminderWorker, notifications")]
    S = {}
    for k, (n, sub) in enumerate(store):
        S[n] = d.box(90 + k * 292, 990, 268, 86, n, fill=SOFT["pink"], size=15, bold=True, sub=sub)
    d.edge(A["LoginActivity"], S["Firebase Authentication"], "sign in", color=STRONG["pink"], pa=(70 + 2 * 186 + 84, 210), pb=(224, 990), lx=0.15, ly=0.15)
    d.edge(G["SubscriptionRepository"], S["Cloud Firestore"], "add, update, delete, snapshot listener", color=STRONG["pink"], pa=(192, 790), pb=(90 + 292 + 134, 990), lx=0.5, ly=0.5)
    d.edge(G["ActivityLog"], S["Realtime Database"], "push()", color=STRONG["pink"], pa=(80 + 735 + 112, 790), pb=(90 + 584 + 134, 990))
    d.edge(G["Prefs"], S["SharedPreferences"], color=STRONG["pink"], pa=(80 + 490 + 112, 790), pb=(90 + 876 + 134, 990))
    d.edge(G["SubscriptionRepository"], G["ActivityLog"], "logs every change", color=STRONG["blue"], pa=(80 + 225, 742), pb=(80 + 735, 742), lx=0.5, ly=0.5)
    d.text(800, 1130, "Arrows show how data flows: screens ask the repository, the repository talks to Firebase, and LiveData updates the screens.", size=13, anchor="middle")
    d.save()


if __name__ == "__main__":
    use_case()
    architecture()
