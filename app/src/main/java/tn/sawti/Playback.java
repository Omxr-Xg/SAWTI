package tn.sawti;

/** Serializes playback attempts. A callback only owns the attempt that created it. */
final class Playback {
  enum Step {
    IDLE,
    RECORDING,
    SPEECH,
    SIGNAL,
    FAILED
  }

  private Step step = Step.IDLE;
  private long token;
  private boolean help;

  long token() {
    return token;
  }

  Step step() {
    return step;
  }

  void begin(boolean hasRecording, boolean help) {
    this.help = help;
    advance(hasRecording ? Step.RECORDING : Step.SPEECH);
  }

  void failed(long attempt) {
    if (attempt != token) return;
    switch (step) {
      case RECORDING:
        advance(Step.SPEECH);
        break;
      case SPEECH:
        advance(help ? Step.SIGNAL : Step.FAILED);
        break;
      case SIGNAL:
        advance(Step.FAILED);
        break;
      default:
        break;
    }
  }

  void stop() {
    advance(Step.IDLE);
  }

  private void advance(Step next) {
    token++;
    step = next;
  }
}
