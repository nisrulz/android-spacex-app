package server

import (
	"log"
	"net/http"
)

func corsMiddleware(next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("Access-Control-Allow-Origin", "*")
		w.Header().Set("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
		w.Header().Set("Access-Control-Allow-Headers", "Content-Type")
		if r.Method == http.MethodOptions {
			w.WriteHeader(http.StatusOK)
			return
		}
		next.ServeHTTP(w, r)
	})
}

func registerResourceRoutes(mux *http.ServeMux, prefix string, handler http.HandlerFunc) {
	mux.HandleFunc(prefix+"/", handler)
	mux.HandleFunc(prefix, handler)
}

func registerImageRoutes(mux *http.ServeMux) {
	mux.Handle("/images/", http.StripPrefix("/images/", http.FileServer(http.FS(imagesFS))))
}

// ListenAndServe serves the API over HTTP.
func ListenAndServe(addr string) error {
	return http.ListenAndServe(addr, apiHandler("Routes registered:"))
}

// ListenAndServeTLS serves the API over HTTPS.
func ListenAndServeTLS(addr, certFile, keyFile string) error {
	return http.ListenAndServeTLS(addr, certFile, keyFile, apiHandler("Routes registered (TLS):"))
}

func apiHandler(routeLogHeading string) http.Handler {
	mux := http.NewServeMux()
	registerImageRoutes(mux)

	registerResourceRoutes(mux, "/v5/launches", handleV5Launches)
	registerResourceRoutes(mux, "/v4/launches", handleV4Launches)

	// Resource groups — each follows same {base}/ and {base} pattern
	registerResourceRoutes(mux, "/v4/capsules", handleCapsules)
	registerResourceRoutes(mux, "/v4/cores", handleCores)
	registerResourceRoutes(mux, "/v4/crew", handleCrew)
	registerResourceRoutes(mux, "/v4/dragons", handleDragons)
	registerResourceRoutes(mux, "/v4/history", handleHistory)
	registerResourceRoutes(mux, "/v4/landpads", handleLandpads)
	registerResourceRoutes(mux, "/v4/launchpads", handleLaunchpads)
	registerResourceRoutes(mux, "/v4/payloads", handlePayloads)
	registerResourceRoutes(mux, "/v4/rockets", handleRockets)
	registerResourceRoutes(mux, "/v4/ships", handleShips)
	registerResourceRoutes(mux, "/v4/starlink", handleStarlink)

	// Single-object resources
	mux.HandleFunc("/v4/company", handleCompany)
	mux.HandleFunc("/v4/roadster", handleRoadster)
	mux.HandleFunc("/v4/roadster/query", handleRoadsterQuery)

	// Health
	mux.HandleFunc("/healthz", handleHealth)

	log.Print(routeLogHeading)
	log.Printf("  GET /healthz")
	log.Printf("  GET /v5/launches, /v5/launches/{id}, /latest, /next, /past, /upcoming")
	log.Printf("  POST /v5/launches/query")
	log.Printf("  GET /v4/launches, /v4/launches/{id}, /latest, /next, /past, /upcoming")
	log.Printf("  POST /v4/launches/query")
	for _, name := range resourceNames {
		log.Printf("  GET /v4/%s, GET /v4/%s/{id}, POST /v4/%s/query", name, name, name)
	}
	log.Printf("  GET /v4/company")
	log.Printf("  GET /v4/roadster, POST /v4/roadster/query")

	return corsMiddleware(mux)
}
