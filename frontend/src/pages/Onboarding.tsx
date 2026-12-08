import { useState, type FormEvent } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { ArrowLeft, ArrowRight, ShieldCheck } from "lucide-react";
import { Link, useNavigate } from "react-router-dom";
import { saveProfile, type InvestorProfile } from "../api";

export default function Onboarding() {
  const [amount, setAmount] = useState("10000");
  const [riskTolerance, setRiskTolerance] = useState<InvestorProfile["riskTolerance"]>("MEDIUM");
  const [timeHorizon, setTimeHorizon] = useState<InvestorProfile["timeHorizon"]>("YEARS_1_TO_5");
  const [includedSectors, setIncludedSectors] = useState("");
  const [avoidedSectors, setAvoidedSectors] = useState("");
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const mutation = useMutation({
    mutationFn: saveProfile,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["recommendations"] });
      navigate("/recommendations");
    },
  });

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    mutation.mutate({
      investableAmount: Number(amount), riskTolerance, timeHorizon, includedSectors, avoidedSectors,
    });
  }

  return (
    <main className="onboarding-shell">
      <header className="onboarding-top"><Link to="/" className="brand"><span className="brand-mark">S</span><span>stock<span className="brand-light">pilot</span></span></Link><span className="secure-label"><ShieldCheck size={15} /> Private investor profile</span></header>
      <div className="onboarding-layout">
        <section className="onboarding-intro"><span className="eyebrow">A PLAN BUILT AROUND YOU</span><h1>Invest with a little more <span>intention.</span></h1><p>Tell us what you’re working with and what feels right. We’ll shape a diversified watchlist to help you get started.</p><div className="intro-benefit"><span>01</span><div><strong>Made for your goals</strong><p>Your time horizon and risk comfort guide every suggestion.</p></div></div><div className="intro-benefit"><span>02</span><div><strong>Clear, not complicated</strong><p>See suggested dollar amounts and the thinking behind each pick.</p></div></div><div className="intro-note">You can update your preferences at any time.</div></section>
        <form className="onboarding-form" onSubmit={submit}>
          <div className="form-step"><span>YOUR INVESTOR PROFILE</span><span>01 <i>/ 01</i></span></div>
          <h2>Let’s get to know you</h2>
          <p className="form-copy">A few details help us tailor the experience to you.</p>
          <label className="form-label" htmlFor="amount">How much are you looking to invest?</label>
          <div className="currency-field"><span>$</span><input id="amount" type="number" min="1" step="0.01" value={amount} onChange={(event) => setAmount(event.target.value)} required aria-describedby="amount-hint" /></div>
          <span id="amount-hint" className="field-hint">Your total investable amount in U.S. dollars.</span>

          <fieldset className="choice-fieldset"><legend>What’s your risk comfort?</legend><div className="choice-row">{(["LOW", "MEDIUM", "HIGH"] as const).map((level) => <button type="button" className={riskTolerance === level ? "choice-card selected" : "choice-card"} key={level} aria-pressed={riskTolerance === level} onClick={() => setRiskTolerance(level)}><span>{level === "LOW" ? "Steady" : level === "MEDIUM" ? "Balanced" : "Growth"}</span><small>{level === "LOW" ? "Lower ups & downs" : level === "MEDIUM" ? "A mix of both" : "Comfortable with swings"}</small></button>)}</div></fieldset>

          <label className="form-label" htmlFor="horizon">When might you need this money?</label>
          <select id="horizon" className="select-field" value={timeHorizon} onChange={(event) => setTimeHorizon(event.target.value as InvestorProfile["timeHorizon"])}>
            <option value="UNDER_1Y">Less than 1 year</option><option value="YEARS_1_TO_5">1–5 years</option><option value="OVER_5Y">5+ years</option>
          </select>

          <div className="optional-fields"><label className="form-label" htmlFor="include-sectors">Sectors to include <span>optional</span></label><input id="include-sectors" className="text-field" value={includedSectors} onChange={(event) => setIncludedSectors(event.target.value)} placeholder="e.g. Technology, Healthcare" /><label className="form-label" htmlFor="avoid-sectors">Sectors to avoid <span>optional</span></label><input id="avoid-sectors" className="text-field" value={avoidedSectors} onChange={(event) => setAvoidedSectors(event.target.value)} placeholder="e.g. Energy" /><small>Separate sector names with commas.</small></div>

          {mutation.isError && <p className="form-error" role="alert">{mutation.error.message}</p>}
          {mutation.isSuccess && <p className="form-success" role="status">Profile saved. Your recommendations are ready.</p>}
          <button type="submit" className="primary-button" disabled={mutation.isPending}>{mutation.isPending ? "Saving profile…" : "Build my recommendations"} <ArrowRight size={16} /></button>
          <Link className="back-link" to="/"><ArrowLeft size={14} /> Back to dashboard</Link>
        </form>
      </div>
      <footer className="onboarding-disclaimer">StockPilot provides educational insights only and is not financial advice. Investing involves risk, including possible loss of principal.</footer>
    </main>
  );
}
