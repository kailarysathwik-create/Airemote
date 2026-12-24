# Demo testing guide

Use this guide to collect reproducible feedback from people who choose to try the demo. The browser demo requests camera access. Participants can decline or stop at any time.

## Browser session

1. Open [the live demo](https://airemote.kpnstudios.com) or serve `www` locally as described in the README.
2. Select **Start Camera** and allow access if the participant agrees.
3. Show an open palm in good lighting, then point to move the cursor.
4. Pinch the thumb and index finger over a tile. Note whether the intended tile opens.
5. Record what worked, what was confusing, and any repeatable failures.

## Feedback

Use the [demo feedback issue template](https://github.com/kailarysathwik-create/Airemote/issues/new/choose) for browser and device details, steps, and observations. Avoid collecting names, camera footage, or screenshots containing personal information.

## Offline checks

Run `python -m unittest discover -s tests -v` from the repository root to check local page references and the camera button. These checks do not validate camera hardware or gesture accuracy.
