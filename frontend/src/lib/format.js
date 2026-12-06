export function formatInr(value) {
  const num = Number(value ?? 0);
  return '₹' + num.toLocaleString('en-IN', {
    minimumFractionDigits: num % 1 === 0 ? 0 : 2,
    maximumFractionDigits: 2
  });
}

export function discountPercent(mrp, price) {
  const m = Number(mrp || 0);
  const p = Number(price || 0);
  if (!m || m <= p) return 0;
  return Math.round(((m - p) / m) * 100);
}

export const POWER_TYPE_META = {
  zero_power: {
    label: 'Zero Power',
    subtitle: 'Blu screen protection & fashion frames'
  },
  single_vision: {
    label: 'Single Vision',
    subtitle: 'For distance or near vision (spherical / cylindrical)'
  },
  progressive: {
    label: 'Bifocal / Progressive',
    subtitle: 'Distance & reading in one seamless lens'
  },
  reading: {
    label: 'Reading',
    subtitle: 'Crisp near-vision clarity for books & screens'
  }
};

export const FRAME_TYPE_LABELS = {
  full_rim: 'Full Rim',
  half_rim: 'Half Rim',
  rimless: 'Rimless'
};

export function formatFrameType(ft) {
  if (!ft) return '';
  return FRAME_TYPE_LABELS[ft.toLowerCase()] || ft.replace(/_/g, ' ');
}

export function formatDate(iso) {
  if (!iso) return '';
  return new Date(iso).toLocaleDateString('en-IN', {
    day: 'numeric',
    month: 'short',
    year: 'numeric'
  });
}
