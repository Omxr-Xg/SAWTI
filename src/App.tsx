import { useEffect, useRef, useState } from 'react'
import type { ReactNode } from 'react'

const initialPhrase = 'نحب نشرب شوية ماء'
const quickPhrases = ['بدّللي قعدتي', 'نحب نحكي معاك']
const topics = [
  { id: 'food', title: 'الماكلة', color: 'bg-[#ffe2cd]', phrases: [initialPhrase, 'أنا جيعان', 'نحب ناكل', 'ما عادش نحب'] },
  { id: 'comfort', title: 'راحتي', color: 'bg-[#ead9fa]', phrases: ['بدّللي قعدتي', 'نحب نرتاح', 'بردت', 'سخنت'] },
  { id: 'health', title: 'صحّتي', color: 'bg-[#cef3de]', phrases: ['نحسّ بوجيعة', 'نحب نمشي للطبيب', 'نحب دوايا', 'نحب نمشي للبيت متاع الراحة'] },
  { id: 'house', title: 'الدار', color: 'bg-[#ffefca]', phrases: ['حلّ الباب', 'سكّر الضوّ', 'وين تليفوني؟', 'نحب نروّح'] },
  { id: 'talk', title: 'نحكيو', color: 'bg-[#c8e8f7]', phrases: ['نحب نحكي معاك', 'عاود قولها', 'بالشوية، يعيشك', 'يعطيك الصحّة'] },
  { id: 'feelings', title: 'مشاعري', color: 'bg-[#fbd9db]', phrases: ['أنا فرحان', 'أنا مقلق', 'أنا خايف', 'توحّشتك'] },
  { id: 'illness', title: 'المرض', color: 'bg-[#e4e9fc]', phrases: ['نحب دوايا', 'نحب الزيت', 'نحب العسل'] },
] as const

const iconPaths = {
  grid: <><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></>,
  check: <path d="m3 12 6 6L21 6" strokeWidth="3.3"/>,
  cross: <path d="m6 6 12 12M18 6 6 18" strokeWidth="3.3"/>,
  bell: <><path d="M18 8a6 6 0 0 0-4.5-5.8 1.5 1.5 0 0 0-3 0A6 6 0 0 0 6 8v3c0 3.5-2.5 4-2.5 6 0 .7.5 1 1.5 1h14c1 0 1.5-.3 1.5-1 0-2-2.5-2.5-2.5-6Z"/><path d="M9 18a3 3 0 0 0 6 0"/></>,
  star: <path d="m12 2 3 6.3 7 .9-5.1 4.9 1.3 6.9-6.2-3.3-6.2 3.3 1.3-6.9L2 9.2l7-.9Z"/>,
  sound: <><path d="M3 9h3l5-4.5v15L6 15H3a1 1 0 0 1-1-1v-4a1 1 0 0 1 1-1Z" fill="currentColor"/><path d="M16 8a6.5 6.5 0 0 1 0 8m3.4-11a11 11 0 0 1 0 14"/></>,
  stop: <rect x="5" y="5" width="14" height="14" rx="2" fill="currentColor"/>,
  keyboard: <><rect x="2" y="5" width="20" height="14" rx="2"/><path d="M6 9h.1m3 0h.1m3 0h.1m3 0h.1m3 0h.1M6 13h.1m3 0h.1m3 0h.1m3 0h.1m3 0h.1M9 16h6"/></>,
  erase: <><path d="M8 5h12a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H8l-6-7Z"/><path d="m12 9.5 5 5m0-5-5 5"/></>,
  bubble: <path d="M22 11c0 4.4-4.5 8-10 8-1 0-2.1-.1-3-.4L4 21l.8-4.2A7.4 7.4 0 0 1 2 11c0-4.4 4.5-8 10-8s10 3.6 10 8Z"/>,
  back: <path d="M3 12h17m-7-7 7 7-7 7"/>,
}

function Icon({ name, className = '', filled = false }: { name: keyof typeof iconPaths; className?: string; filled?: boolean }) {
  return <svg viewBox="0 0 24 24" aria-hidden="true" className={`shrink-0 ${className}`} fill={filled ? 'currentColor' : 'none'} stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round">{iconPaths[name]}</svg>
}

function Illustration({ id }: { id: typeof topics[number]['id'] }) {
  const artwork: Record<typeof id, ReactNode> = {
    food: <>
      <path d="M9 15h59l-9 65c-1 10-41 10-43 0Z" fill="#d9f4ff" stroke="#08474c" strokeWidth="3.4"/>
      <path d="M16 40c12-6 32-5 45 0l-6 36c-1 8-31 8-34 0Z" fill="#59c3e5"/>
      <ellipse cx="38" cy="40" rx="22" ry="4" fill="#8cdbef"/>
      <path d="m17 23 7 53" stroke="#fff" strokeWidth="3" opacity=".85" strokeLinecap="round"/>
      <ellipse cx="38.5" cy="15" rx="30" ry="6" fill="#e7f8fc" stroke="#08474c" strokeWidth="3.4"/>
      <path d="M84 52c9-10 28-9 30 8 3 15-10 32-21 31-4 0-7-3-10-2-5 2-12 3-18-4-8-8-12-24-6-32 6-8 17-6 25-1Z" fill="#e44c3f"/>
      <path d="M109 53c6 18-10 34-18 35 9 9 26-10 23-28-.5-3-2-5-5-7Z" fill="#c6322b"/>
      <path d="M84 51c0-7-2-13-5-17" fill="none" stroke="#60301e" strokeWidth="4.3" strokeLinecap="round"/>
      <path d="M85 47c3-13 12-18 24-18-1 11-8 18-24 18Z" fill="#218444"/>
      <path d="M66 61q1-6 6-7" fill="none" stroke="#ffb2a0" strokeWidth="3" strokeLinecap="round"/>
    </>,
    comfort: <>
      <path d="M25 13c7-7 16 0 27 0 18 2 39 1 55-1 8 0 13 5 9 12-10 17-6 27-13 45-3 10 2 17-4 21-5 4-16-1-24-1-17 2-34 0-49-4-8-2-17 6-23 0-4-5 3-13 4-21 1-20 15-35 18-51Z" fill="#a77bc9"/>
      <path d="M114 16c8 4-1 14-3 23-4 13-3 21-8 33-2 10 3 16-5 20-4 2-15-2-22-2-19 2-38-1-50-4-8-2-16 5-22 1 7-2 14-10 24-8 21 6 44 7 58 2 5-2 7 8 11 4 4-4-3-9-1-19 4-18 7-35 18-50Z" fill="#704698"/>
      <path d="M19 49q19-6 37 1m-17-22q10 14 17 19m13-20q-8 13-10 22m30-4q-17-1-28 6m-12 7q-10 8-15 16m31-17q9 10 14 19" fill="none" stroke="#8255a9" strokeWidth="2.4" strokeLinecap="round"/>
      <ellipse cx="57" cy="50" rx="6" ry="5.3" fill="#714298"/>
    </>,
    health: <>
      <path d="M35 13C17 9 16 18 20 34c5 23 14 34 29 34 16 0 24-14 29-35 4-16 3-23-15-20" fill="none" stroke="#07444a" strokeWidth="5.5" strokeLinecap="round"/>
      <path d="M26 49c5 12 13 20 23 20 11 0 19-8 24-20" fill="none" stroke="#086563" strokeWidth="7" strokeLinecap="round"/>
      <path d="M49 70c0 34 32 35 41 12" fill="none" stroke="#083943" strokeWidth="6.3" strokeLinecap="round"/>
      <circle cx="93" cy="69" r="13.3" fill="#daddd8" stroke="#083943" strokeWidth="4.5"/><circle cx="93" cy="69" r="5" fill="#748186"/>
      <rect x="30" y="7" width="12" height="10" rx="5" fill="#092e37"/><rect x="57" y="7" width="12" height="10" rx="5" fill="#092e37"/>
    </>,
    house: <>
      <path d="M79 16h15v36H79z" fill="#a9301e"/><rect x="77" y="13" width="19" height="8" rx="2.5" fill="#c74928"/>
      <path d="m56 20 43 31v42H17V52Z" fill="#fff3dc"/><path d="m56 21 44 32v8L56 31 17 60v-8Z" fill="#f6d6aa"/>
      <path d="m7 53 48-36a3 3 0 0 1 4 0l47 36" fill="none" stroke="#ce492a" strokeWidth="10" strokeLinecap="round" strokeLinejoin="round"/>
      <path d="M31 93V59q0-4 4-4h15q4 0 4 4v34" fill="#ac682e"/><circle cx="48" cy="75" r="2" fill="#78431e"/>
      <rect x="67" y="56" width="19" height="18" rx="1" fill="#85512b"/><path d="M71 60h11v10H71z" fill="#bde4ef"/><path d="M76.5 60v10" stroke="#fff1cf" strokeWidth="2"/>
      <path d="M0 94c-7-5 0-12 5-11-4-7 9-15 15-8 1 2 1 5 0 8 8-4 16 4 12 11Z" fill="#218744"/>
      <path d="M87 94c-3-7 4-13 11-10 1-4 3-10 10-12 9-2 13 7 10 12 8 0 10 8 4 10Z" fill="#208746"/><path d="M110 94c-1-7 4-11 9-11 7 0 8 8 3 11Z" fill="#096c39"/>
    </>,
    talk: <>
      <path d="M15 69l4-14C1 38 7 12 31 8c32-7 58 5 58 26 0 18-19 31-53 27l-17 9q-5 3-4-1Z" fill="#006e69"/>
      <path d="M15 69l4-14c-8-6-13-18-9-28 0 17 15 31 39 30l-13 4-17 9q-5 3-4-1Z" fill="#005751"/>
      <circle cx="32" cy="33" r="3.6" fill="#fff"/><circle cx="46" cy="33" r="3.6" fill="#fff"/><circle cx="60" cy="33" r="3.6" fill="#fff"/>
      <path d="M113 95l-14-8C73 91 52 83 49 68c-4-16 12-26 33-26 24-1 40 9 40 25 0 9-5 15-11 18l4 9q1 3-2 1Z" fill="#a7e0cb"/>
      <circle cx="72" cy="67" r="3.5" fill="#00605b"/><circle cx="85" cy="67" r="3.5" fill="#00605b"/><circle cx="98" cy="67" r="3.5" fill="#00605b"/>
    </>,
    feelings: <>
      <path d="M54 92C35 83 12 68 12 49c0-24 29-30 41-9 10-23 41-25 43 0 3 20-24 42-42 52Z" fill="#e94e44"/>
      <path d="M54 92C25 77 9 61 13 45c2-9 9-14 16-15-13 8-13 32 25 62Z" fill="#ee6256"/>
      <path d="m84 12 1-10m14 16 7-8m2 20 10-3" fill="none" stroke="#c72120" strokeWidth="5.5" strokeLinecap="round"/>
    </>,
    illness: <>
      <path d="M34 32V19a6 6 0 0 1 6-6h37a6 6 0 0 1 6 6v13" fill="none" stroke="#255073" strokeWidth="6" strokeLinejoin="round"/>
      <rect x="10" y="31" width="98" height="58" rx="15" fill="#7399d9"/>
      <path d="M10 57h98v17a15 15 0 0 1-15 15H25a15 15 0 0 1-15-15Z" fill="#4f78b7"/>
      <rect x="41" y="42" width="36" height="36" rx="10" fill="#f9fbff"/>
      <path d="M59 51v18m-9-9h18" fill="none" stroke="#bf3447" strokeWidth="5" strokeLinecap="round"/>
    </>,
  }
  return <svg aria-hidden="true" viewBox="-3 -2 130 103" className="h-auto w-[40%] max-w-[84px] shrink-0">{artwork[id]}</svg>
}

function StatusBar() {
  return <div aria-hidden="true" dir="ltr" className="flex h-[7cqw] min-h-7 items-start justify-between px-[4.4cqw] pt-[1.25cqw] font-sans text-[3.55cqw] leading-none text-[#222b2d]">
    <span>10:24</span>
    <span className="flex items-center gap-[1.45cqw]">
      <svg viewBox="0 0 72 22" className="h-[4cqw] w-[15.7cqw]" fill="currentColor"><path d="M0 6a19 19 0 0 1 27 0l-2.6 2.6a15.5 15.5 0 0 0-21.8 0Zm4 4a13.5 13.5 0 0 1 19 0l-2.6 2.6a9.7 9.7 0 0 0-13.8 0Zm4 4a7.8 7.8 0 0 1 11 0l-2.6 2.6a4 4 0 0 0-5.8 0Zm4 4a2.2 2.2 0 0 1 3 0l-1.5 1.5Z"/><rect x="37" y="13" width="3.7" height="7" rx="1"/><rect x="42.5" y="10" width="3.7" height="10" rx="1"/><rect x="48" y="6" width="3.7" height="14" rx="1"/><rect x="53.5" y="2" width="3.7" height="18" rx="1"/><rect x="66" y="3" width="13" height="17" rx="2" transform="translate(-7 0)"/><rect x="62" y="1" width="7" height="4" rx="1"/></svg>
      92%
    </span>
  </div>
}

const tap = 'min-h-14 rounded-[clamp(11px,2.8cqw,15px)] active:brightness-95'
const keys = Array.from('ابتثجحخدذرزسشصضطظعغفقكلمنهويأةىء')
const allPhrases = [...new Set([...quickPhrases, ...topics.flatMap(topic => [...topic.phrases])])]

export default function App() {
  const [phrase, setPhrase] = useState(initialPhrase)
  const [favorites, setFavorites] = useState<string[]>([])
  const [view, setView] = useState<'home' | 'favorites' | typeof topics[number]['id']>('home')
  const [keyboard, setKeyboard] = useState(false)
  const [simple, setSimple] = useState(false)
  const [reading, setReading] = useState(false)
  const [status, setStatus] = useState('')
  const utterance = useRef<SpeechSynthesisUtterance | null>(null)
  const heading = useRef<HTMLHeadingElement>(null)
  const field = useRef<HTMLTextAreaElement>(null)
  const keyboardButton = useRef<HTMLButtonElement>(null)
  const origin = useRef<HTMLButtonElement | null>(null)
  const selected = topics.find(topic => topic.id === view)
  const saved = favorites.includes(phrase.trim())
  const matches = allPhrases.filter(item => item !== phrase.trim() && item.startsWith(phrase.trim()))
  const suggestions = (matches.length ? matches : allPhrases.filter(item => item !== phrase.trim())).slice(0, 3)

  useEffect(() => () => {
    utterance.current = null
    window.speechSynthesis?.cancel()
  }, [])

  useEffect(() => {
    if (view !== 'home') heading.current?.focus()
  }, [view])

  function stop() {
    utterance.current = null
    window.speechSynthesis?.cancel()
    setReading(false)
  }

  function speak(text: string) {
    if (!text.trim()) return
    stop()
    if (!window.speechSynthesis || !('SpeechSynthesisUtterance' in window)) {
      setStatus('القراية بالصوت موش متوفّرة في المتصفّح هذا.')
      return
    }
    const speech = new SpeechSynthesisUtterance(text.trim())
    const voices = window.speechSynthesis.getVoices()
    const voice = voices.find(item => item.lang.toLowerCase().replace('_', '-') === 'ar-tn') ?? voices.find(item => /^ar(?:[-_]|$)/i.test(item.lang))
    if (voice) speech.voice = voice
    speech.lang = voice?.lang ?? 'ar-TN'
    speech.rate = 0.9
    const finish = (event: Event) => {
      if (utterance.current !== speech) return
      utterance.current = null
      setReading(false)
      if (event.type === 'error') setStatus('ما نجّمتش نقرا. تثبّت إلّي الصوت العربي موجود في جهازك.')
    }
    speech.onend = finish
    speech.onerror = finish
    utterance.current = speech
    setStatus('')
    setReading(true)
    window.speechSynthesis.speak(speech)
  }

  function choose(text: string, read = false) {
    setPhrase(text)
    setStatus('')
    if (read) speak(text)
    else if (reading) stop()
  }

  function back() {
    if (keyboard) {
      setKeyboard(false)
      requestAnimationFrame(() => keyboardButton.current?.focus())
    } else if (view !== 'home') {
      setView('home')
      requestAnimationFrame(() => origin.current?.focus())
    }
  }

  function open(next: typeof view, button: HTMLButtonElement) {
    origin.current = button
    setKeyboard(false)
    setView(next)
  }

  function toggleFavorite() {
    const text = phrase.trim()
    if (!text) return
    setFavorites(items => saved ? items.filter(item => item !== text) : [...items, text])
    setStatus(saved ? 'تنحّات من المفضّلة.' : 'تزادِت للمفضّلة.')
  }

  function editPhrase(text?: string) {
    const input = field.current
    const start = keyboard && input ? input.selectionStart : phrase.length
    const end = keyboard && input ? input.selectionEnd : phrase.length
    const from = text === undefined && start === end ? start - (Array.from(phrase.slice(0, start)).pop()?.length ?? 0) : start
    setPhrase(phrase.slice(0, from) + (text ?? '') + phrase.slice(end))
    if (keyboard && input) {
      const caret = from + (text?.length ?? 0)
      requestAnimationFrame(() => input.setSelectionRange(caret, caret))
    }
  }

  const phraseRow = (text: string) => <button key={text} type="button" aria-pressed={phrase === text} onClick={() => choose(text)} className={`${tap} flex w-full items-center gap-[5.5cqw] border-[1.5px] border-[#a7baba] bg-[#fdfdfd] px-[3.8cqw] py-1 text-start text-[clamp(21px,6.05cqw,30px)] leading-[1.2] aria-pressed:border-teal-ink aria-pressed:bg-[#e2f4ed]`}>
    <Icon name="bubble" className="size-[7.1cqw] text-[#075b58]"/><span className="min-w-0 break-words pt-1">{text}</span>
  </button>

  return (
    <div className="@container mx-auto flex min-h-dvh w-full max-w-[480px] flex-col bg-paper shadow-[0_0_48px_#12352b12]" onKeyDown={event => { if (event.key === 'Escape') { if (reading) stop(); else back() } }}>
      <StatusBar />
      <main className="flex flex-1 flex-col px-[1.7cqw]">
        <header className="flex min-h-[19.6cqw] items-center justify-between gap-2 px-[1.1cqw] pb-[.5cqw]">
          <h1 className="flex items-center gap-[2cqw] text-[10.8cqw] leading-none">
            <svg viewBox="0 0 56 48" aria-hidden="true" className="h-[9.5cqw] w-[11.2cqw]" fill="none" stroke="#00786e" strokeWidth="8.2" strokeLinecap="round"><path d="M4 20v8m12-16v24M28 5v38m12-30v22m12-15v8"/></svg>
            <span className="pt-[1cqw]">صوتي</span>
          </h1>
          <button type="button" aria-pressed={simple} onClick={() => { setSimple(!simple); setView('home'); setKeyboard(false) }} className={`flex min-h-14 items-center gap-[2cqw] rounded-[3.65cqw] border-[1.7px] border-ink px-[3.45cqw] text-[clamp(17px,5cqw,25px)] ${simple ? 'bg-[#d6f0e5]' : ''}`}>
            <Icon name="grid" className="size-[6.1cqw]"/><span className="pt-[.6cqw]">تبسيط</span>
          </button>
        </header>

        <div className={`mt-[.85cqw] grid grid-cols-3 gap-[1.55cqw] ${simple ? 'auto-rows-[minmax(106px,28cqw)]' : 'auto-rows-[minmax(64px,20cqw)]'}`} aria-label="ردود سريعة">
          {([
            ['إي', 'check', 'bg-[#b3eacd] text-[#003e25]'],
            ['لا', 'cross', 'bg-[#ffd7bc] text-[#800909]'],
            ['عاونّي', 'bell', 'bg-[#fbd0d6] text-[#78090d]'],
          ] as const).map(([label, icon, color]) => <button key={label} type="button" onClick={() => choose(label, true)} className={`${color} flex min-w-0 flex-col items-center justify-center gap-[.35cqw] rounded-[3.2cqw] text-[clamp(24px,7.1cqw,35px)] leading-[1.05] active:brightness-95`}>
            <Icon name={icon} className="size-[8.65cqw]"/><span className="pt-[.65cqw]">{label}</span>
          </button>)}
        </div>

        <section aria-label="الجملة اللي باش تتقرا" className="mt-[3.25cqw] flex min-h-[40cqw] flex-col justify-between gap-[3cqw] rounded-[4.45cqw] border-2 border-[#007b71] bg-[#fdfdfd] px-[2.2cqw] pt-[2.5cqw] pb-[2.75cqw]">
          <div className="flex min-h-[16.2cqw] items-start gap-1">
            {keyboard ? <textarea ref={field} autoComplete="off" inputMode="none" value={phrase} onChange={event => setPhrase(event.target.value)} rows={2} aria-label="اكتب الجملة" placeholder="اكتب جملة" className="mt-1 min-h-14 w-full resize-y rounded-lg border border-[#a7baba] px-2 py-1 text-[clamp(20px,6cqw,28px)] leading-tight" /> : <p className="min-w-0 flex-1 break-words pt-[2.7cqw] pe-1 text-[clamp(22px,7.4cqw,36px)] leading-[1.12]">{phrase || 'اكتب جملة وإلّا اختار وحدة'}</p>}
            <button type="button" aria-label="المفضّلة: زيد الجملة وإلّا نحّيها" aria-pressed={saved} disabled={!phrase.trim()} onClick={toggleFavorite} className="grid min-h-14 min-w-14 shrink-0 place-items-center rounded-xl text-[#a77300] disabled:opacity-50"><Icon name="star" filled={saved} className="size-[7.7cqw]"/></button>
          </div>
          <div className="flex min-h-[14.5cqw] gap-[1.65cqw]">
            <button type="button" disabled={!reading && !phrase.trim()} onClick={() => reading ? stop() : speak(phrase)} className={`${tap} flex min-w-0 flex-1 items-center justify-center gap-[2.9cqw] bg-[#00665f] px-1 text-[clamp(24px,7cqw,34px)] leading-none text-white disabled:bg-[#426a67]`}>
              <span className="pt-[.8cqw]">{reading ? 'وقّف' : 'احكي'}</span><Icon name={reading ? 'stop' : 'sound'} className="size-[9.5cqw]"/>
            </button>
            <button ref={keyboardButton} type="button" aria-label={keyboard ? 'سكّر الكلافيي' : 'حلّ الكلافيي'} aria-expanded={keyboard} onClick={() => { if (keyboard) back(); else { setKeyboard(true); requestAnimationFrame(() => { field.current?.focus(); field.current?.setSelectionRange(phrase.length, phrase.length) }) } }} className={`${tap} grid min-w-14 w-[15.2cqw] place-items-center border-[1.5px] border-[#dfded8] ${keyboard ? 'bg-[#d6f0e5]' : 'bg-paper'}`}><Icon name="keyboard" className="size-[8.7cqw]"/></button>
            <button type="button" aria-label="امحي حرف" onClick={() => editPhrase()} disabled={!phrase} className={`${tap} grid min-w-14 w-[15.2cqw] place-items-center border-[1.5px] border-[#dfded8] bg-paper disabled:text-[#586b6d]`}><Icon name="erase" className="size-[8.45cqw]"/></button>
          </div>
          <p role="status" className={status ? 'text-base leading-tight text-teal-ink' : 'sr-only'}>{status}</p>
        </section>

        {keyboard ? <section aria-label="الكلافيي" className="mt-3 grid gap-2 pb-3">
          <button type="button" onClick={back} className={`${tap} flex items-center gap-2 px-2 text-xl text-teal-ink`}><Icon name="back" className="size-6"/>ارجع</button>
          <h2 className="text-2xl">اقتراحات</h2>
          {suggestions.map(phraseRow)}
          <div className="grid grid-cols-[repeat(5,minmax(0,1fr))] gap-1" aria-label="حروف عربي">
            {keys.map(key => <button type="button" key={key} onClick={() => editPhrase(key)} className={`${tap} border border-[#a7baba] bg-white text-2xl`}>{key}</button>)}
            <button type="button" onClick={() => editPhrase(' ')} className={`${tap} col-span-2 border border-[#a7baba] bg-white text-lg`}>فراغ</button>
            <button type="button" onClick={() => editPhrase('؟')} className={`${tap} border border-[#a7baba] bg-white text-2xl`}>؟</button>
          </div>
        </section> : view !== 'home' ? <section className="mt-4 flex flex-col gap-2 pb-3">
          <button type="button" onClick={back} className={`${tap} flex items-center gap-2 self-start px-2 text-xl text-teal-ink`}><Icon name="back" className="size-6"/>ارجع</button>
          <h2 ref={heading} tabIndex={-1} className="px-1 text-3xl">{selected?.title ?? 'المفضّلة'}</h2>
          {(selected?.phrases ?? favorites).map(phraseRow)}
          {!selected && favorites.length === 0 && <p className="rounded-xl border border-[#a7baba] bg-white p-4 text-xl">ما فماش جمل في المفضّلة. اضغط على النجمة باش تزيد جملة.</p>}
        </section> : <>
          {!simple && <section className="mt-[3.85cqw]" aria-labelledby="quick-title">
            <h2 id="quick-title" className="mb-[2.8cqw] px-[.75cqw] text-[clamp(24px,6.65cqw,32px)] leading-none">جمل سريعة</h2>
            <div className="grid gap-[1.95cqw]">{quickPhrases.map(phraseRow)}</div>
          </section>}
          {!simple && <section className="mt-[4.8cqw]" aria-labelledby="topics-title">
            <h2 id="topics-title" className="mb-[3.5cqw] px-[.75cqw] text-[clamp(24px,6.65cqw,32px)] leading-none">المواضيع</h2>
            <div className="grid grid-cols-2 gap-[1.55cqw]">
              {topics.map(topic => <button type="button" key={topic.id} onClick={event => open(topic.id, event.currentTarget)} className={`${tap} ${topic.color} flex min-h-[max(56px,17.2cqw)] min-w-0 items-center gap-[1.1cqw] px-[1.6cqw] py-[.65cqw] text-[clamp(16px,5.95cqw,28px)] leading-none`}>
                <Illustration id={topic.id}/><span className="min-w-0 flex-1 pt-[.85cqw]">{topic.title}</span>
              </button>)}
            </div>
          </section>}
          <button type="button" onClick={event => open('favorites', event.currentTarget)} className={`${tap} mt-[2.3cqw] flex w-full items-center justify-center gap-2 border border-[#b1beb7] bg-[#fdfcf8] text-xl`}><Icon name="star" className="size-6 text-[#a77300]"/>المفضّلة</button>
        </>}
      </main>
      <div aria-hidden="true" className="sticky bottom-0 z-10 mt-[.8cqw] grid h-[2.8cqw] min-h-3 shrink-0 place-items-center bg-paper"><span className="h-[.9cqw] min-h-[3px] w-[26cqw] rounded-full bg-[#3c3d3b]"/></div>
    </div>
  )
}
