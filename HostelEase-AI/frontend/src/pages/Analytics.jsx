import useFetch from '../hooks/useFetch';
import { BarChart, StatCard, SENTIMENT_COLORS, URGENCY_COLORS } from '../components/DashboardCharts';
import { ErrorState, LoadingSkeleton } from '../components/Feedback';

export default function Analytics() {
  const { data: d, loading, error, reload } = useFetch('/api/dashboard/warden');
  if (loading) return <LoadingSkeleton rows={5} />;
  if (error) return <ErrorState message={error} onRetry={reload} />;
  return (
    <div>
      <h1>Sentiment & complaint analytics</h1>
      <div className="grid-4">
        <StatCard label="Average sentiment (0-100)" value={d.averageSentimentScore} accent="#a855f7" />
        <StatCard label="Resolution rate" value={`${d.resolutionRate}%`} accent="#10b981" />
        <StatCard label="Avg resolution (hours)" value={d.avgResolutionHours} accent="#14b8a6" />
        <StatCard label="Open high/critical" value={d.highPriorityOpen} accent="#ef4444" />
      </div>
      <div className="grid-2">
        <BarChart title="Sentiment distribution" data={d.sentimentDistribution} colors={SENTIMENT_COLORS} />
        <BarChart title="Urgency distribution" data={d.urgencyDistribution} colors={URGENCY_COLORS} />
        <BarChart title="By category" data={d.byCategory} />
        <BarChart title="Monthly trend" data={d.monthlyTrend} />
      </div>
    </div>
  );
}
