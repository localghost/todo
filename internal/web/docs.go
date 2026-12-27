package web

import (
	"bytes"
	"html/template"
	"io/fs"
	"net/http"
	"strings"

	"github.com/yuin/goldmark"
	"github.com/yuin/goldmark/ast"
	"github.com/yuin/goldmark/extension"
	"github.com/yuin/goldmark/parser"
	"github.com/yuin/goldmark/text"
)

// WithPrivacyPolicy serves privacy-policy.md from fsys at /privacy. Without
// it, /privacy answers 404.
func WithPrivacyPolicy(fsys fs.FS) Option { return func(s *server) { s.docsFS = fsys } }

// WithGuideURL sets the address of the user guide, which is a separate site
// (ADR 13). The Help links go there, and /guide redirects there. Empty means
// no links, and /guide answers 404.
func WithGuideURL(url string) Option { return func(s *server) { s.guideURL = url } }

// guideRedirect sends old links to /guide and /guide-images/ to the user
// guide, which moved to its own site (ADR 13).
func (s *server) guideRedirect(w http.ResponseWriter, r *http.Request) {
	if s.guideURL == "" {
		http.NotFound(w, r)
		return
	}
	http.Redirect(w, r, s.guideURL, http.StatusMovedPermanently)
}

// guideView is the privacy policy, rendered once at start (canvas page 2,
// "privacy policy at /privacy"). It once also held the user guide.
type guideView struct {
	Intro    template.HTML  // the title and the text before the first section
	Sections []guideSection // the level-2 headings, for the contents list
	Body     template.HTML  // the sections
}

type guideSection struct {
	ID    string
	Title string
}

// renderGuide turns a Markdown page into HTML. Raw HTML in the Markdown is
// not rendered (goldmark's default), so the page cannot add scripts.
func renderGuide(md []byte) (*guideView, error) {
	gm := goldmark.New(goldmark.WithExtensions(extension.GFM), goldmark.WithParserOptions(parser.WithAutoHeadingID()))
	doc := gm.Parser().Parse(text.NewReader(md))
	v := &guideView{}
	for n := doc.FirstChild(); n != nil; n = n.NextSibling() {
		if h, ok := n.(*ast.Heading); ok && h.Level == 2 {
			id, _ := h.AttributeString("id")
			idBytes, _ := id.([]byte)
			v.Sections = append(v.Sections, guideSection{ID: string(idBytes), Title: string(h.Lines().Value(md))})
		}
	}
	var buf bytes.Buffer
	if err := gm.Renderer().Render(&buf, md, doc); err != nil {
		return nil, err
	}
	html := buf.String()
	cut := strings.Index(html, "<h2")
	if cut < 0 {
		cut = len(html)
	}
	v.Intro, v.Body = template.HTML(html[:cut]), template.HTML(html[cut:])
	return v, nil
}

// docPage is the data of the doc template: a page from docs/.
type docPage struct {
	Title string
	Doc   *guideView
}

// privacyPage shows the privacy policy (canvas page 2, "privacy policy at
// /privacy", option A). It needs no session.
func (s *server) privacyPage(w http.ResponseWriter, r *http.Request) {
	if s.privacy == nil {
		http.NotFound(w, r)
		return
	}
	s.render(w, r, http.StatusOK, part{"doc", docPage{"Privacy policy", s.privacy}})
}
