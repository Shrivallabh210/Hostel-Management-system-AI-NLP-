import { useEffect, useState } from 'react';

/** Floating button shown after scrolling down. Native <button>, so keyboard accessible. */
export default function ScrollToTopButton({ threshold = 300 }) {
  const [visible, setVisible] = useState(false);
  useEffect(() => {
    const onScroll = () => setVisible(window.scrollY > threshold);
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, [threshold]);
  if (!visible) return null;
  const go = () => {
    const reduce = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
    window.scrollTo({ top: 0, behavior: reduce ? 'auto' : 'smooth' });
  };
  return <button type="button" className="scroll-top" onClick={go} aria-label="Scroll to top">↑</button>;
}
