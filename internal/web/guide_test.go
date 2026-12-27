package web_test

import (
	"net/http"
	"os"
	"path/filepath"
	"strings"
	"testing"

	"todo/internal/web"
)

const testGuideURL = "https://example.org/guide/"

// The user guide is a separate site (ADR 13): old links to /guide and
// /guide-images/ go there with a 301, with no session.
func TestGuideRedirects(t *testing.T) {
	env := newTestEnv(t, web.WithGuideURL(testGuideURL))
	for _, path := range []string{"/guide", "/guide-images/list.png"} {
		rec := do(t, env.H, "GET", path, nil, anon)
		if rec.Code != http.StatusMovedPermanently || rec.Header().Get("Location") != testGuideURL {
			t.Errorf("%s: status %d, Location %q; want 301 to %s", path, rec.Code, rec.Header().Get("Location"), testGuideURL)
		}
	}
}

// With no guide address, /guide answers 404 and no page links a guide.
func TestGuideOff(t *testing.T) {
	env := newTestEnv(t)
	for _, path := range []string{"/guide", "/guide-images/list.png"} {
		if rec := do(t, env.H, "GET", path, nil, anon); rec.Code != http.StatusNotFound {
			t.Errorf("%s: status %d, want 404", path, rec.Code)
		}
	}
	for _, path := range []string{"/login", "/signup"} {
		body := do(t, env.H, "GET", path, nil, anon).Body.String()
		assertNotContains(t, body, "user guide", "/guide")
		assertContains(t, body, `<p class="auth-foot"><a href="/privacy">Privacy policy</a></p>`)
	}
	for _, path := range []string{"/", "/account", "/labels"} {
		body := do(t, env.H, "GET", path, nil, nil).Body.String()
		assertNotContains(t, body, ">Help<", ">User guide<", "/guide")
	}
}

// The list, the login and sign-up pages, the Account page and the Labels page
// link the guide.
func TestGuideLinks(t *testing.T) {
	env := newTestEnv(t, web.WithGuideURL(testGuideURL))
	assertContains(t, do(t, env.H, "GET", "/", nil, nil).Body.String(), ` · <a href="`+testGuideURL+`">Help</a> · <a href="/account">Account</a>`)
	for _, path := range []string{"/login", "/signup"} {
		assertContains(t, do(t, env.H, "GET", path, nil, anon).Body.String(), `<p class="auth-foot">New here? <a href="`+testGuideURL+`">Read the user guide</a> · `)
	}
	assertContains(t, do(t, env.H, "GET", "/account", nil, nil).Body.String(), `<a href="/">← Back to my list</a> · <a href="`+testGuideURL+`">User guide</a>`)
	assertContains(t, do(t, env.H, "GET", "/labels", nil, nil).Body.String(), `<a href="/">← Back to my list</a> · <a href="`+testGuideURL+`">User guide</a>`)
}

// Every Undo (a deleted item, a repeating item checked off, removed notes)
// shows for 5 seconds, and the guide says the same.
func TestUndoShowsFiveSeconds(t *testing.T) {
	h, _ := newTestApp(t)
	js := do(t, h, "GET", "/static/app.js", nil, nil).Body.String()
	assertContains(t, js, "const UNDO_MS = 5000;")
	pages, err := filepath.Glob("../../docs/guide/web/*.md")
	if err != nil || len(pages) == 0 {
		t.Fatalf("no web pages of the guide: %v", err)
	}
	var all strings.Builder
	for _, p := range pages {
		md, err := os.ReadFile(p)
		if err != nil {
			t.Fatal(err)
		}
		all.Write(md)
		all.WriteString("\n")
	}
	text := strings.Join(strings.Fields(all.String()), " ")
	if n := strings.Count(text, "5 seconds"); n != 3 || strings.Contains(text, "8 seconds") {
		t.Fatalf("the guide names \"5 seconds\" %d times (want 3) or still names \"8 seconds\"", n)
	}
}
