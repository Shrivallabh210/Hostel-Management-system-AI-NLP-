export default function Help() {
  return (
    <div>
      <h1>Help & about</h1>
      <div className="card stack">
        <h3>How it works</h3>
        <p>Submit a complaint, and the built-in Java NLP engine analyses its tone, suggests a category and flags possible hazards. A warden reviews it and updates its status: Submitted → Acknowledged → In progress → Resolved.</p>
        <h3>About the AI</h3>
        <p>The analysis is <strong>rule-based</strong> (word lists and keyword rules), not a trained machine-learning model. Sentiment score = round((tanh(Σ word weights / 3) + 1) / 2 × 100). Urgency comes from explicit hazard rules, never from negative tone alone. Wardens can override priority.</p>
        <h3>Anonymous reports</h3>
        <p>Wardens cannot see who submitted an anonymous complaint. The system still stores the student's identity, and administrators with database access can see it.</p>
        <p className="muted small">HostelEase AI · college academic project.</p>
      </div>
    </div>
  );
}
