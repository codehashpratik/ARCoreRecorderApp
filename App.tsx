import React, { useRef, useState } from 'react';
import {
  SafeAreaView,
  View,
  Text,
  TouchableOpacity,
  PermissionsAndroid,
  Platform,
  NativeModules,
  requireNativeComponent,
  findNodeHandle,
} from 'react-native';

const ARCoreRecorderNativeView = requireNativeComponent('ARCoreRecorderView');
const { ARCoreRecorderModule } = NativeModules;

export default function App() {
  const viewRef = useRef(null);
  const [recording, setRecording] = useState(false);
  const [output, setOutput] = useState<string | null>(null);
  const [intrinsics, setIntrinsics] = useState<any>(null);

  const getPerms = async () => {
    if (Platform.OS !== 'android') return true;
    const res = await PermissionsAndroid.requestMultiple([
      PermissionsAndroid.PERMISSIONS.CAMERA,
      PermissionsAndroid.PERMISSIONS.RECORD_AUDIO,
    ]);
    return Object.values(res).every(
      r => r === PermissionsAndroid.RESULTS.GRANTED,
    );
  };

  // const start = async () => {
  //   if (!(await getPerms())) return;
  //   await ARCoreRecorderModule.startRecording(findNodeHandle(viewRef.current));
  //   setRecording(true);
  //   setOutput(null);
  // };

  // const start = async () => {
  //   console.log('Start pressed');

  //   if (!(await getPerms())) return;
  //   console.log('ARCoreRecorderModule is', ARCoreRecorderModule);
  //   const filePath = await ARCoreRecorderModule.startRecording(
  //     findNodeHandle(viewRef.current),
  //   );
  //   console.log('Recording started, saving to:', filePath);
  //   // setRecording(true);
  //   // setOutput(null);
  //   try {
  //     const ok = await ARCoreRecorderModule.startRecording(
  //       findNodeHandle(viewRef.current),
  //     );
  //     console.log('Recording started:', ok);
  //     setRecording(true);
  //   } catch (err) {
  //     console.error('startRecording failed:', err);
  //   }
  // };

  const start = async () => {
    console.log('Start pressed');

    if (!(await getPerms())) return;

    try {
      const filePath = await ARCoreRecorderModule.startRecording(
        findNodeHandle(viewRef.current),
      );
      console.log('Recording started, saving to:', filePath);
      setRecording(true);
      setOutput(null);
    } catch (err) {
      console.error('startRecording failed:', err);
    }
  };

  const stop = async () => {
    const file = await ARCoreRecorderModule.stopRecording(
      findNodeHandle(viewRef.current),
    );
    setRecording(false);
    setOutput(file);
    const intr = await ARCoreRecorderModule.getIntrinsics(
      findNodeHandle(viewRef.current),
    );
    setIntrinsics(intr);
  };

  return (
    <SafeAreaView style={{ flex: 1, backgroundColor: '#000' }}>
      <ARCoreRecorderNativeView ref={viewRef} style={{ flex: 1 }} />
      <View
        style={{
          position: 'absolute',
          bottom: 24,
          left: 0,
          right: 0,
          alignItems: 'center',
        }}
      >
        {!recording ? (
          <TouchableOpacity
            onPress={start}
            style={{ backgroundColor: 'green', padding: 12, borderRadius: 20 }}
          >
            <Text style={{ color: 'white' }}>Start Recording</Text>
          </TouchableOpacity>
        ) : (
          <TouchableOpacity
            onPress={stop}
            style={{ backgroundColor: 'red', padding: 12, borderRadius: 20 }}
          >
            <Text style={{ color: 'white' }}>Stop Recording</Text>
          </TouchableOpacity>
        )}
        {output && <Text style={{ color: 'white' }}>Saved: {output}</Text>}
        {intrinsics && (
          <View style={{ marginTop: 10 }}>
            <Text style={{ color: 'white' }}>
              Focal: {JSON.stringify(intrinsics.focalLength)}
            </Text>
            <Text style={{ color: 'white' }}>
              Principal: {JSON.stringify(intrinsics.principalPoint)}
            </Text>
            <Text style={{ color: 'white' }}>
              Dims: {JSON.stringify(intrinsics.dimensions)}
            </Text>
          </View>
        )}
      </View>
    </SafeAreaView>
  );
}
