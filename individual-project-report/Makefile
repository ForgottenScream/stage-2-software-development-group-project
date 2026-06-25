FILE ?= individual-project-report
TEX := $(FILE).tex
PDF := $(FILE).pdf
LATEX := latexmk

all: $(PDF)

$(PDF): $(TEX)
	$(LATEX) -pdf -silent $(TEX)
	makeglossaries $(FILE)
	$(LATEX) -pdf -silent $(TEX)

watch-silent: $(PDF)
	$(LATEX) -pdf -pvc -interaction=nonstopmode -silent $(TEX)

clean:
	rm -rf $(PDF) *.aux *.bbl *.blg *.log *.out *.toc *.glo *.acn *.ist *.gls *.glg *.fls *.acr *.alg *.fdb_latexmk && latexmk -C
