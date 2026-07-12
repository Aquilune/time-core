import ProfileOverview from '../components/profile/ProfileOverview'
import ProfileTimeline from '../components/profile/ProfileTimeline'
import SkillCloud from '../components/profile/SkillCloud'

export default function ProfilePage() {
  return (
    <div className="space-y-6">
      <ProfileOverview />
      <div className="grid gap-6 lg:grid-cols-[1fr_420px]">
        <ProfileTimeline />
        <SkillCloud />
      </div>
    </div>
  )
}
