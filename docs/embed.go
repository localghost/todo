// Package docs holds the privacy policy, which the app serves at /privacy.
// The user guide in guide/ is a separate site on GitHub Pages (ADR 13).
package docs

import "embed"

// Privacy holds privacy-policy.md.
//
//go:embed privacy-policy.md
var Privacy embed.FS
