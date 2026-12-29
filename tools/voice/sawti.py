"""Local voice preparation and experimental Apple Silicon voice synthesis for SAWTI."""
import argparse
import io
import math
import os
from pathlib import Path
import shutil
import subprocess
import sys
import wave
import zipfile

ROOT = Path(__file__).resolve().parent
MODEL = "mlx-community/chatterbox-multilingual-v3"
TOKENIZER = "mlx-community/S3TokenizerV2"
RATE = 24000


def phrases(path):
    lines = [line.strip() for line in path.read_text(encoding="utf-8-sig").splitlines() if line.strip()]
    if not 1 <= len(lines) <= 120 or len(lines) != len(set(lines)) or any(len(x) > 200 for x in lines):
        raise ValueError("Prévoir de 1 à 120 phrases distinctes, 200 caractères maximum.")
    return lines


def pcm(data):
    with wave.open(io.BytesIO(data)) as audio:
        if (audio.getnchannels(), audio.getframerate(), audio.getsampwidth()) != (1, RATE, 2):
            raise ValueError("Format attendu WAV mono 24 kHz 16 bits.")
        return audio.readframes(audio.getnframes())


def wav(raw):
    if not 4800 <= len(raw) <= RATE * 30 or len(raw) % 2:
        raise ValueError("Durée hors limites de 0,1 à 15 secondes.")
    samples = memoryview(raw).cast("h")
    if sum(abs(n) > 100 for n in samples) <= 240:
        raise ValueError("Signal trop faible ou silence.")
    data = io.BytesIO()
    with wave.open(data, "wb") as audio:
        audio.setparams((1, 2, RATE, 0, "NONE", ""))
        audio.writeframes(raw)
    return data.getvalue()


def prepare(source, start, duration, out):
    if not source.is_file() or not math.isfinite(start) or start < 0 or not 6 <= duration <= 10:
        raise ValueError("Choisir un fichier et un passage de 6 à 10 secondes.")
    ffmpeg = shutil.which("ffmpeg")
    if not ffmpeg:
        import imageio_ffmpeg
        ffmpeg = imageio_ffmpeg.get_ffmpeg_exe()
    raw = subprocess.check_output([
        ffmpeg, "-nostdin", "-loglevel", "error", "-protocol_whitelist", "file,pipe",
        "-ss", str(start), "-i", str(source.resolve()), "-t", str(duration),
        "-vn", "-ac", "1", "-ar", str(RATE), "-f", "s16le", "-"
    ])
    if len(raw) < RATE * 12:
        raise ValueError("Extrait disponible trop court, choisir un début plus tôt.")
    data = wav(raw)
    with out.open("xb") as dest:
        dest.write(data)
    print("Référence prête. Écouter avant toute synthèse. Une seule personne, aucun tiers audible.")


def pack(folder, out):
    lines = phrases(folder / "phrases.txt")
    clips = []
    total = 0
    for i, line in enumerate(lines, 1):
        data = wav(pcm((folder / f"{i:03}.wav").read_bytes()))
        total += len(data)
        if total > 12 * 1024 * 1024:
            raise ValueError("Lot supérieur à 12 Mio. Créer plusieurs petits lots.")
        clips.append((line, data))
    with zipfile.ZipFile(out, "x", zipfile.ZIP_DEFLATED) as z:
        for i, (line, data) in enumerate(clips, 1):
            z.writestr(f"{i:03}.txt", line.encode("utf-8"))
            z.writestr(f"{i:03}.wav", data)
    print(len(clips), "phrases. Confirmer chaque extrait dans SAWTI.")


def download():
    # No private file is opened by this command.
    from huggingface_hub import snapshot_download
    for repo in (MODEL, TOKENIZER):
        snapshot_download(repo_id=repo, allow_patterns=["*.json", "model.safetensors"])
    print("Modèles en cache. Déconnecter le réseau avant la suite.")


def generate(reference, folder, script):
    os.environ.update(HF_HUB_OFFLINE="1", TRANSFORMERS_OFFLINE="1", HF_HUB_DISABLE_TELEMETRY="1")
    from mlx_audio.tts import load
    import numpy as np
    raw = pcm(reference.read_bytes())
    if not RATE * 12 <= len(raw) <= RATE * 20:
        raise ValueError("Il faut un extrait de 6 à 10 secondes.")
    wav(raw)
    lines = phrases(script)
    model = load(MODEL)
    folder.mkdir(mode=0o700, parents=True, exist_ok=False)
    (folder / "phrases.txt").write_text("\n".join(lines)+"\n", encoding="utf-8")
    for i, text in enumerate(lines, 1):
        part = next(model.generate(text=text, ref_audio=str(reference.resolve()), lang_code="ar",
                                   temperature=0.7, max_new_tokens=350, verbose=False))
        if part.sample_rate != RATE:
            raise ValueError("Fréquence de sortie inattendue.")
        signal = np.asarray(part.audio, dtype=np.float32).reshape(-1)
        if not np.isfinite(signal).all():
            raise ValueError("Signal invalide.")
        raw_out = (np.clip(signal, -1, 1)*32767).astype("<i2").tobytes()
        (folder / f"{i:03}.wav").write_bytes(wav(raw_out))
        print(f"{i}/{len(lines)}")
    print("Écouter chaque fichier, vérifier le sens et le timbre avec la personne avant l’export.")


def main():
    os.umask(0o077)
    os.environ["HF_HUB_DISABLE_TELEMETRY"] = "1"
    cli = argparse.ArgumentParser(description=__doc__)
    sub = cli.add_subparsers(dest="action", required=True)
    sub.add_parser("modeles")
    prep = sub.add_parser("extraire")
    prep.add_argument("source", type=Path)
    prep.add_argument("--debut", type=float, default=0)
    prep.add_argument("--duree", type=float, default=8)
    prep.add_argument("--sortie", type=Path, default=Path("reference.wav"))
    gen = sub.add_parser("generer")
    gen.add_argument("reference", type=Path)
    gen.add_argument("dossier", type=Path)
    gen.add_argument("--phrases", type=Path, default=ROOT/"phrases.txt")
    for parser in (prep, gen):
        parser.add_argument("--accord", action="store_true", required=True,
                            help="Je confirme l’accord de la personne pour cet usage de sa voix.")
    export = sub.add_parser("exporter")
    export.add_argument("dossier", type=Path)
    export.add_argument("sortie", type=Path)
    args = cli.parse_args()
    if args.action == "modeles":
        download()
    elif args.action == "extraire":
        prepare(args.source, args.debut, args.duree, args.sortie)
    elif args.action == "generer":
        generate(args.reference, args.dossier, args.phrases)
    else:
        pack(args.dossier, args.sortie)


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, wave.Error, subprocess.CalledProcessError) as error:
        sys.exit(str(error))
