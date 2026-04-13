package main

import (
	"fmt"
	"log"
	"net/http"
	"os"
)

func main() {
	enableFeatureX := os.Getenv("ENABLE_FEATURE_X") == "true"
	version := os.Getenv("SERVICE_VERSION")
	if version == "" {
		version = "v1"
	}

	http.HandleFunc("/ping", func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("X-Service-Version", version)
		fmt.Fprintf(w, "pong from %s", version)
	})

	if enableFeatureX {
		http.HandleFunc("/feature", func(w http.ResponseWriter, r *http.Request) {
			w.Header().Set("X-Service-Version", version)
			fmt.Fprintf(w, "Feature X is enabled! (version: %s)", version)
		})
	}

	log.Printf("Server running on :8080 (version: %s, feature_x: %v)", version, enableFeatureX)
	log.Fatal(http.ListenAndServe(":8080", nil))
}
