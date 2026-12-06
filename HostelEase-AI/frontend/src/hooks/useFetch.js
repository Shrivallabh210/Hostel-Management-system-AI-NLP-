import { useCallback, useEffect, useState } from 'react';
import api, { errorMessage } from '../api/client';

/** GET helper returning {data, loading, error, reload}. */
export default function useFetch(url, params) {
  const [state, setState] = useState({ data: null, loading: true, error: null });
  const key = JSON.stringify(params || {});
  const load = useCallback(() => {
    setState((s) => ({ ...s, loading: true, error: null }));
    return api.get(url, { params: params ? JSON.parse(key) : undefined })
      .then((r) => setState({ data: r.data, loading: false, error: null }))
      .catch((e) => setState({ data: null, loading: false, error: errorMessage(e) }));
  }, [url, key]);
  useEffect(() => { load(); }, [load]);
  return { ...state, reload: load };
}
