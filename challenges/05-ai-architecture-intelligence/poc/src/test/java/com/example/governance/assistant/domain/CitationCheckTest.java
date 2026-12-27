package com.example.governance.assistant.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CitationCheckTest {

    private final CitationCheck check = new CitationCheck();
    private final DesignDocument document = new DesignDocument("doc",
            "# Market data ingest\n\nIngests prices under our confidential market feeds contract and publishes them. "
                    + "Runs on public cloud.\n\nPrice data is classified internal.");

    @Test
    void citedSentenceIsTheWholeSentenceAroundTheQuote() {
        assertThat(check.citedSentence(document, "confidential market feeds contract"))
                .isEqualTo("Ingests prices under our confidential market feeds contract and publishes them.");
    }

    @Test
    void citationNotFoundFallsBackToTheCitationItself() {
        assertThat(check.citedSentence(document, "not in the text")).isEqualTo("not in the text");
    }

    @Test
    void onlyAnEntailedVerdictVerifies() {
        assertThat(check.judge(new VerifierVerdict(VerifierVerdict.Verdict.ENTAILED, "ok", null), document).status())
                .isEqualTo(Verification.Status.VERIFIED);
        assertThat(check.judge(new VerifierVerdict(VerifierVerdict.Verdict.CANNOT_TELL, "vague", null), document)
                .status()).isEqualTo(Verification.Status.DISPUTED);
    }

    @Test
    void contradictionIsKeptOnlyWhenItIsInTheDocumentWordForWord() {
        Verification real = check.judge(new VerifierVerdict(VerifierVerdict.Verdict.NOT_ENTAILED, "contract",
                "Price data is classified internal."), document);
        Verification invented = check.judge(new VerifierVerdict(VerifierVerdict.Verdict.NOT_ENTAILED, "contract",
                "The data is public."), document);

        assertThat(real.contradiction()).isEqualTo("Price data is classified internal.");
        assertThat(invented.contradiction()).isNull();
    }
}
