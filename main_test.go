package main

import (
	"bytes"
	"testing"
)

func TestRun(t *testing.T) {
	for _, tc := range []struct {
		name string
		args []string
		want string
		code int
	}{
		{"zero", []string{"0"}, "0 B\n", 0},
		{"boundary", []string{"1024"}, "1.0 KiB\n", 0},
		{"fraction", []string{"1536"}, "1.5 KiB\n", 0},
		{"negative", []string{"-1"}, "", 2},
		{"text", []string{"abc"}, "", 2},
		{"missing", nil, "", 2},
		{"extra", []string{"1", "2"}, "", 2},
	} {
		t.Run(tc.name, func(t *testing.T) {
			var out, errOut bytes.Buffer
			code := run(tc.args, &out, &errOut)
			if code != tc.code || out.String() != tc.want || (errOut.Len() > 0) != (tc.code != 0) {
				t.Fatalf("code=%d stdout=%q stderr=%q", code, out.String(), errOut.String())
			}
		})
	}
}
