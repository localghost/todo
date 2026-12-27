package docs_test

import (
	"os"
	"path/filepath"
	"regexp"
	"strings"
	"testing"
)

// pages returns the Markdown pages of the user guide (docs/guide/), by path.
func pages(t *testing.T) map[string]string {
	t.Helper()
	out := map[string]string{}
	err := filepath.WalkDir("guide", func(path string, d os.DirEntry, err error) error {
		if err != nil || d.IsDir() || filepath.Ext(path) != ".md" {
			return err
		}
		b, err := os.ReadFile(path)
		out[path] = string(b)
		return err
	})
	if err != nil || len(out) < 5 {
		t.Fatalf("guide pages: %d, %v", len(out), err)
	}
	return out
}

// An image can have attributes, such as { width="280" }, before its caption.
var image = regexp.MustCompile(`!\[[^\]]*\]\(([^)\s]+)\)(?:\{[^}\n]*\})?(\n/// caption\n)?`)

// Every screenshot exists and has a caption under it (a "/// caption" block).
// `mise run guide:build` checks the links too, but needs Zensical; this test
// needs only Go.
func TestGuideImages(t *testing.T) {
	n := 0
	for path, md := range pages(t) {
		for _, m := range image.FindAllStringSubmatch(md, -1) {
			n++
			if _, err := os.Stat(filepath.Join(filepath.Dir(path), m[1])); err != nil {
				t.Errorf("%s: no image %s", path, m[1])
			}
			if m[2] == "" {
				t.Errorf("%s: no caption under %s", path, m[1])
			}
		}
	}
	if n < 20 {
		t.Errorf("the guide shows %d images, want at least 20", n)
	}
}

// The Android screenshots are in android/images/, the others in images/, so
// each part of the guide is published with its own images (ADR 13).
func TestGuideImagesInTheirPart(t *testing.T) {
	for path, md := range pages(t) {
		android := strings.HasPrefix(path, filepath.Join("guide", "android")+string(filepath.Separator))
		for _, m := range image.FindAllStringSubmatch(md, -1) {
			full := filepath.ToSlash(filepath.Clean(filepath.Join(filepath.Dir(path), m[1])))
			if strings.HasPrefix(full, "guide/android/") != android {
				t.Errorf("%s shows %s from the other part of the guide", path, m[1])
			}
		}
	}
}

var (
	heading = regexp.MustCompile(`(?m)^#{1,3} .*$`)
	// An image with its caption block.
	figure = regexp.MustCompile(`(?s)!\[[^\]]*\]\([^)]+\)[^\n]*\n/// caption\n.*?\n///`)
)

// On the Android page each feature has its text first and its screenshot
// directly after it: no two images follow each other without text between
// them, and no section starts with an image.
func TestAndroidGuideTextBeforeEachImage(t *testing.T) {
	b, err := os.ReadFile("guide/android/index.md")
	if err != nil {
		t.Fatal(err)
	}
	md := string(b)
	end := 0
	for _, f := range figure.FindAllStringIndex(md, -1) {
		between := md[end:f[0]]
		if hs := heading.FindAllStringIndex(between, -1); hs != nil {
			between = between[hs[len(hs)-1][1]:]
		}
		if strings.TrimSpace(between) == "" {
			t.Errorf("no text directly before %s", strings.SplitN(md[f[0]:], "\n", 2)[0])
		}
		end = f[1]
	}
	if end == 0 {
		t.Error("no images on the Android page")
	}

	files, err := filepath.Glob("guide/android/images/*.png")
	if err != nil {
		t.Fatal(err)
	}
	for _, f := range files {
		if !strings.Contains(md, "(images/"+filepath.Base(f)+")") {
			t.Errorf("the Android page does not show %s", f)
		}
	}
}

// The guide covers each feature of the README list "What it does".
func TestGuideCoversTheFeatures(t *testing.T) {
	var all strings.Builder
	for _, md := range pages(t) {
		all.WriteString(md)
	}
	for _, want := range []string{"**Hide done**", "**Clear done**", "calendar icon", "`1430`", "+5 min",
		"notification", "grip (⋮⋮)", "arrow", "Overdue items", "color wheel", "**Delete**",
		"Show only the items of one label", "time zone"} {
		if !strings.Contains(all.String(), want) {
			t.Errorf("the guide does not contain %q", want)
		}
	}
}
