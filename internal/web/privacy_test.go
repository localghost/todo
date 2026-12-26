package web_test

import (
	"net/http"
	"strings"
	"testing"
	"testing/fstest"

	"todo/docs"
	"todo/internal/web"
)

// The privacy policy (canvas page 2, "privacy policy at /privacy", option A)
// is public: it opens with no session, with the look of the user guide.
func TestPrivacyIsPublic(t *testing.T) {
	env := newTestEnv(t, web.WithPrivacyPolicy(docs.Privacy))
	rec := do(t, env.H, "GET", "/privacy", nil, anon)
	if rec.Code != http.StatusOK {
		t.Fatalf("status = %d, want 200", rec.Code)
	}
	body := rec.Body.String()
	assertContains(t, body, "<title>Privacy policy – TooDoo</title>", `<h1 id="privacy-policy">Privacy policy</h1>`,
		`<a href="/">Open the app →</a>`, `<p id="guide-toc-title">Contents</p>`,
		`<li><a href="#who-is-responsible">Who is responsible</a></li>`, `<h2 id="your-rights">Your rights</h2>`,
		"<table>", "zkostrzewa.dev@gmail.com")
	assertNotContains(t, body, "<script", `<a href="/privacy">`)
	if strings.Index(body, `id="guide-toc-title"`) > strings.Index(body, `<h2 id="who-is-responsible">`) {
		t.Errorf("the contents list must come before the first section")
	}
}

// The policy is the same for everyone, so the browser may keep it for an hour.
func TestPrivacyCacheAndCSP(t *testing.T) {
	env := newTestEnv(t, web.WithPrivacyPolicy(docs.Privacy))
	rec := do(t, env.H, "GET", "/privacy", nil, anon)
	if got := rec.Header().Get("Cache-Control"); got != "public, max-age=3600" {
		t.Errorf("Cache-Control = %q", got)
	}
	if got := rec.Header().Get("Content-Security-Policy"); got != wantCSP {
		t.Errorf("CSP = %q", got)
	}
}

// With no docs, or docs without privacy-policy.md, /privacy answers 404.
func TestPrivacyMissing(t *testing.T) {
	if rec := do(t, newTestEnv(t).H, "GET", "/privacy", nil, anon); rec.Code != http.StatusNotFound {
		t.Errorf("no docs: status %d, want 404", rec.Code)
	}
	env := newTestEnv(t, web.WithPrivacyPolicy(fstest.MapFS{"other.md": {Data: []byte("# Other\n")}}))
	if rec := do(t, env.H, "GET", "/privacy", nil, anon); rec.Code != http.StatusNotFound {
		t.Errorf("no policy: status %d, want 404", rec.Code)
	}
}

// Raw HTML in the Markdown is not rendered, so the page cannot add scripts.
func TestPrivacyDropsRawHTML(t *testing.T) {
	md := "# Privacy policy\n\n## A\n\n<script>alert(1)</script>\n\nText <b>bold</b>.\n"
	env := newTestEnv(t, web.WithPrivacyPolicy(fstest.MapFS{"privacy-policy.md": {Data: []byte(md)}}))
	body := do(t, env.H, "GET", "/privacy", nil, anon).Body.String()
	assertNotContains(t, body, "<script>alert", "<b>bold</b>")
	assertContains(t, body, `<h2 id="a">A</h2>`)
}

// Option A: the login, sign-up and Account pages link the policy. The main
// list does not.
func TestPrivacyLinks(t *testing.T) {
	env := newTestEnv(t, web.WithPrivacyPolicy(docs.Privacy), web.WithGuideURL(testGuideURL))
	for _, path := range []string{"/login", "/signup"} {
		assertContains(t, do(t, env.H, "GET", path, nil, anon).Body.String(),
			`<p class="auth-foot">New here? <a href="`+testGuideURL+`">Read the user guide</a> · <a href="/privacy">Privacy policy</a></p>`)
	}
	assertContains(t, do(t, env.H, "GET", "/account", nil, nil).Body.String(),
		`<a href="/">← Back to my list</a> · <a href="`+testGuideURL+`">User guide</a> · <a href="/privacy">Privacy policy</a>`)
	assertNotContains(t, do(t, env.H, "GET", "/", nil, nil).Body.String(), `href="/privacy"`)
}
