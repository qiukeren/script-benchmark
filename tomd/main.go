package main

import (
	"encoding/json"
	"fmt"
	"io/ioutil"
	"log"
	"os"
	"strings"
	"time"

	"github.com/olekukonko/tablewriter"
)

type ScriptRuntime struct {
	Language string `json:"language"`
	Runtime  string `json:"runtime"`
	Version  string `json:"version"`
}
type Output struct {
	HostLanguage string `json:"hostLanguage"`
	Language     string `json:"language"`

	Cached bool `json:"cached"`

	ScriptRuntime ScriptRuntime `json:"runtime"`

	Script      string  `json:"script"`
	Parameter   string  `json:"parameter"`
	Counter     float64 `json:"counter"`
	TotalNs     float64 `json:"totalNs"`
	AvgMicroSec float64 `json:"avgMicroSec"`
}

func main() {
	start := time.Now()
	b, _ := ioutil.ReadFile("benchjson.log")
	outputs := strings.Split(string(b), "\n")

	os.Remove("Readme.md")
	r, err := os.OpenFile("Readme.md", os.O_RDWR|os.O_CREATE|os.O_TRUNC, 0644)
	if err != nil {
		log.Panic(err)
	}

	r.Write([]byte("### Generate:" + start.Format("2006-01-02 15:04:05")))
	r.Write([]byte("\n"))
	r.Write([]byte("\n"))

	var hostLanguages = map[string][]Output{}

	for _, output := range outputs {
		if strings.TrimSpace(output) == "" {
			continue
		}
		var o Output
		json.Unmarshal([]byte(output), &o)
		hostLanguages[o.HostLanguage] = append(hostLanguages[o.HostLanguage], o)
	}

	for hostLanguage, outputs := range hostLanguages {
		r.Write([]byte("### Generate:" + hostLanguage))
		r.Write([]byte("\n"))
		r.Write([]byte("\n"))

		table := tablewriter.NewWriter(r)
		table.SetHeader([]string{"Language", "Script Runtime", "Script", "Parameter", "Avg Mill Sec", "Counter", "Total Sec"})

		data := [][]string{}

		for _, o := range outputs {

			var row []string

			runtime := o.ScriptRuntime.Runtime + " " + o.ScriptRuntime.Version
			if o.Cached {
				runtime = runtime + "(Singleton)"
			}
			row = append(row,
				o.Language,
				runtime,
				o.Script,
				o.Parameter,
				fmt.Sprintf("%.3f", o.TotalNs/o.Counter/1000/1000),
				fmt.Sprintf("%.0f", o.Counter),
				fmt.Sprintf("%.2f", o.TotalNs/1000/1000/1000),
			)
			data = append(data, row)
		}
		table.SetBorders(tablewriter.Border{Left: true, Top: false, Right: true, Bottom: false})
		table.SetCenterSeparator("|")
		table.AppendBulk(data)

		table.Render()

		r.Write([]byte("\n"))
		r.Write([]byte("\n"))
	}
}
