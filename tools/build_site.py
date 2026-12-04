# /// script
# requires-python = ">=3.12"
# dependencies = ["markdown-it-py"]
# ///
"""Build index.html from challenges/*/solution-design.md, examples/*.md, and the AI prompt log.

The Markdown files are the single source of the design. This script checks that
each design follows the fixed section structure, renders it, and writes one page
with a sidebar per challenge. Worked examples and the prompt log are free-form and appear last. Mermaid diagrams are rendered in the browser by
the vendored library, so the page works offline from a double-click.

Run from the repository root: uv run "tools\\build_site.py"
"""

import html
import re
import sys
from dataclasses import dataclass
from pathlib import Path

from markdown_it import MarkdownIt

ROOT = Path(__file__).resolve().parent.parent
CHALLENGES_DIR = ROOT / "challenges"
EXAMPLES_DIR = ROOT / "examples"
PROMPT_LOG = ROOT / "docs" / "ai-prompt-log.md"
OUTPUT = ROOT / "index.html"
PLACEHOLDER = "_Not yet written._"

REQUIRED_SECTIONS = [
    "Executive Summary",
    "Challenge",
    "Solution Summary",
    "Solution Design",
    "Trade-offs",
    "Risk and Mitigation",
    "Success Metrics",
    "Path to Implementation",
    "What If Something Fails",
    "Conclusion",
]


@dataclass
class Design:
    key: str
    title: str
    sections: list[str]
    body_html: str
    unwritten: int


def slugify(text: str) -> str:
    return re.sub(r"[^a-z0-9]+", "-", text.lower()).strip("-")


def render_heading(self, tokens, idx, options, env):
    text = tokens[idx + 1].content
    tokens[idx].attrSet("id", f"{env['key']}-{slugify(text)}")
    return self.renderToken(tokens, idx, options, env)


def render_fence(self, tokens, idx, options, env):
    token = tokens[idx]
    if token.info.strip() == "mermaid":
        return f'<pre class="mermaid">{html.escape(token.content)}</pre>\n'
    return self.fence(tokens, idx, options, env)


def render_link(self, tokens, idx, options, env):
    # Relative links are written relative to the source file; index.html sits at the root.
    token = tokens[idx]
    href = token.attrGet("href") or ""
    if href and not re.match(r"^([a-z]+:|#|/)", href, re.IGNORECASE):
        target = (env["base"] / href).resolve()
        token.attrSet("href", target.relative_to(ROOT).as_posix())
    return self.renderToken(tokens, idx, options, env)


def make_parser() -> MarkdownIt:
    md = MarkdownIt("commonmark").enable("table")
    md.add_render_rule("heading_open", render_heading)
    md.add_render_rule("fence", render_fence)
    md.add_render_rule("link_open", render_link)
    return md


def load_design(md: MarkdownIt, path: Path, key: str, fixed_sections: bool = True) -> Design:
    text = path.read_text(encoding="utf-8")
    tokens = md.parse(text)
    titles = [tokens[i + 1].content for i, t in enumerate(tokens) if t.type == "heading_open" and t.tag == "h1"]
    sections = [tokens[i + 1].content for i, t in enumerate(tokens) if t.type == "heading_open" and t.tag == "h2"]
    if len(titles) != 1:
        raise ValueError(f"{path}: expected exactly one '# ' title, found {len(titles)}")
    if fixed_sections and sections != REQUIRED_SECTIONS:
        raise ValueError(
            f"{path}: sections must be, in order:\n  {REQUIRED_SECTIONS}\nfound:\n  {sections}"
        )
    return Design(
        key=key,
        title=titles[0],
        sections=sections,
        body_html=md.render(text, {"key": key, "base": path.parent}),
        unwritten=text.count(PLACEHOLDER),
    )


def nav_item(design: Design) -> str:
    links = "".join(
        f'<li><a href="#{design.key}-{slugify(s)}">{html.escape(s)}</a></li>' for s in design.sections
    )
    return (
        f'<li data-challenge="{design.key}"><a class="challenge-link" href="#{design.key}">'
        f"{html.escape(design.title)}</a><ul class=\"sections\">{links}</ul></li>"
    )


PAGE = """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Engineering-Led Architecture Governance: Case Study</title>
<style>
  :root {{ --ink: #1d2433; --muted: #5b6478; --line: #d9dde5; --accent: #1f5fa8; --bg: #f6f7f9; }}
  * {{ box-sizing: border-box; }}
  body {{ margin: 0; font: 16px/1.6 system-ui, -apple-system, "Segoe UI", sans-serif; color: var(--ink); display: flex; }}
  nav {{ position: sticky; top: 0; height: 100vh; overflow-y: auto; width: 300px; flex-shrink: 0;
         background: var(--bg); border-right: 1px solid var(--line); padding: 24px 16px; }}
  nav h1 {{ font-size: 15px; margin: 0 0 16px; color: var(--muted); text-transform: uppercase; letter-spacing: .04em; }}
  nav ul {{ list-style: none; margin: 0; padding: 0; }}
  nav a {{ color: var(--ink); text-decoration: none; display: block; padding: 4px 8px; border-radius: 4px; }}
  nav a:hover, nav a:focus-visible {{ background: #e8ecf3; outline: none; }}
  .challenge-link {{ font-weight: 600; margin-top: 6px; }}
  .sections {{ display: none; padding-left: 12px; font-size: 14px; }}
  li.active > .challenge-link {{ color: var(--accent); }}
  li.active > .sections {{ display: block; }}
  main {{ flex: 1; min-width: 0; padding: 32px 48px 96px; max-width: 1000px; }}
  main h1 {{ font-size: 30px; margin-top: 0; }}
  main h2 {{ border-bottom: 1px solid var(--line); padding-bottom: 4px; margin-top: 40px; }}
  blockquote {{ margin: 0; padding: 8px 16px; border-left: 4px solid var(--accent); background: var(--bg); }}
  table {{ border-collapse: collapse; width: 100%; margin: 12px 0; font-size: 15px; }}
  th, td {{ border: 1px solid var(--line); padding: 6px 10px; text-align: left; vertical-align: top; }}
  th {{ background: var(--bg); }}
  code {{ font-family: ui-monospace, Consolas, monospace; font-size: 14px; }}
  pre:not(.mermaid) {{ background: var(--bg); border: 1px solid var(--line); padding: 12px; overflow-x: auto; }}
  pre.mermaid {{ text-align: center; background: none; }}
  em {{ color: var(--muted); }}
</style>
</head>
<body>
<nav aria-label="Challenges">
  <h1>Case Study</h1>
  <ul>{nav}</ul>
</nav>
<main>
{articles}
</main>
<script src="vendor/mermaid/mermaid.min.js"></script>
<script>
  const challenges = [...document.querySelectorAll("article.challenge")];
  mermaid.initialize({{ startOnLoad: false, theme: "neutral", securityLevel: "strict" }});

  async function show() {{
    const target = decodeURIComponent(location.hash.slice(1)) || challenges[0].id;
    const active = challenges.find((c) => c.id === target.split("-")[0]) ?? challenges[0];
    for (const c of challenges) c.hidden = c !== active;
    for (const li of document.querySelectorAll("nav li[data-challenge]")) {{
      li.classList.toggle("active", li.dataset.challenge === active.id);
    }}
    const pending = active.querySelectorAll("pre.mermaid:not([data-processed])");
    if (pending.length) {{
      try {{ await mermaid.run({{ nodes: pending }}); }} catch (err) {{ console.error(err); }}
    }}
    (document.getElementById(target) ?? active).scrollIntoView();
  }}

  window.addEventListener("hashchange", show);
  show();
</script>
</body>
</html>
"""


def main() -> int:
    md = make_parser()
    folders = sorted(p for p in CHALLENGES_DIR.iterdir() if (p / "solution-design.md").is_file())
    try:
        designs = [load_design(md, f / "solution-design.md", f"c{f.name[:2]}") for f in folders]
        # Example keys must not contain "-": the page script splits anchors on it.
        examples = sorted(EXAMPLES_DIR.glob("*.md")) if EXAMPLES_DIR.is_dir() else []
        designs += [load_design(md, p, f"x{i:02d}", fixed_sections=False) for i, p in enumerate(examples, 1)]
        if PROMPT_LOG.is_file():
            designs.append(load_design(md, PROMPT_LOG, "log", fixed_sections=False))
    except ValueError as err:
        print(f"Build failed: {err}", file=sys.stderr)
        return 1

    articles = "\n".join(
        f'<article class="challenge" id="{d.key}">\n{d.body_html}</article>' for d in designs
    )
    nav = "".join(nav_item(d) for d in designs)
    OUTPUT.write_text(PAGE.format(nav=nav, articles=articles), encoding="utf-8")

    print(f"Wrote {OUTPUT}")
    for d in designs:
        status = "complete" if d.unwritten == 0 else f"{d.unwritten} section(s) not yet written"
        print(f"  {d.title}: {status}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
